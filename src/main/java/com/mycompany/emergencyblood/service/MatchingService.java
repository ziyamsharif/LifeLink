package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.exception.InvalidRequestException;
import com.mycompany.emergencyblood.model.BloodRequest;
import com.mycompany.emergencyblood.model.BloodUnit;
import com.mycompany.emergencyblood.model.NormalUser;
import com.mycompany.emergencyblood.model.RequestStatus;
import com.mycompany.emergencyblood.model.User;
import com.mycompany.emergencyblood.util.Validation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Finds, filters (compatibility, eligibility, verification, strict radius in km)
// and ranks suitable donors using an interchangeable RankingStrategy.
public class MatchingService {
    private final CompatibilityService compatibility = new CompatibilityService();
    private final EligibilityService eligibility = new EligibilityService();
    private RankingStrategy rankingStrategy = new UrgencyWeightedStrategy();

    public void setRankingStrategy(RankingStrategy strategy) {
        if (strategy != null) {
            this.rankingStrategy = strategy;
        }
    }

    public RankingStrategy getRankingStrategy() {
        return rankingStrategy;
    }

    public static class MatchResult {
        private final NormalUser donor;
        private final double distanceKm;
        private final double score;

        public MatchResult(NormalUser donor, double distanceKm, double score) {
            this.donor = donor;
            this.distanceKm = distanceKm;
            this.score = score;
        }

        public NormalUser getDonor() {
            return donor;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public double getScore() {
            return score;
        }

        @Override
        public String toString() {
            String addr = donor.getLocation() != null ? donor.getLocation().getAddress() : "Unknown";
            return String.format("%s (%s) | %s | %.2f km away | Score: %.1f/100",
                    donor.getName(), donor.getBloodGroup(), addr, distanceKm, score);
        }
    }

    public List<MatchResult> matchAndNotifyDonors(
            BloodRequest request,
            User requester,
            List<User> allUsers,
            double maxKm,
            NotificationService notificationService) throws InvalidRequestException {

        Validation.validateRadiusKm(maxKm);
        if (request == null || request.getLocation() == null) {
            throw new InvalidRequestException("Request must have a validated location.");
        }

        request.setSearchRadiusKm(maxKm);
        List<MatchResult> matches = new ArrayList<>();

        for (User u : allUsers) {
            if (!(u instanceof NormalUser donor)) {
                continue;
            }
            if (requester != null && donor.getEmail().equalsIgnoreCase(requester.getEmail())) {
                continue;
            }
            if (!donor.isVerified() || donor.getLocation() == null) {
                continue;
            }
            if (!compatibility.canDonateTo(donor.getBloodGroup(), request.getBloodGroup())) {
                continue;
            }
            if (!eligibility.isEligible(donor)) {
                continue;
            }

            double distanceKm = request.getLocation().distanceTo(donor.getLocation());
            if (distanceKm <= maxKm) {
                double score = rankingStrategy.calculateScore(donor, request, distanceKm, maxKm);
                matches.add(new MatchResult(donor, distanceKm, score));
            }
        }

        matches.sort(Comparator
                .comparingDouble(MatchResult::getScore).reversed()
                .thenComparingDouble(MatchResult::getDistanceKm));

        if (notificationService != null) {
            if (!matches.isEmpty()) {
                request.setStatus(RequestStatus.MATCHING);
                for (MatchResult m : matches) {
                    String msg = String.format(
                            "Emergency %s blood needed (Request #%d, %s) at %s - %.2f km from you.",
                            request.getBloodGroup(),
                            request.getId(),
                            request.getUrgency(),
                            request.getLocation().getAddress(),
                            m.getDistanceKm()
                    );
                    notificationService.sendNotification(m.getDonor(), request.getId(), msg, "PENDING");
                }
            } else if (requester != null) {
                String msg = String.format(
                        "No eligible compatible donor matched within %.2f km of %s for Request #%d (%s). "
                        + "Please expand your search radius or check available blood banks.",
                        maxKm,
                        request.getLocation().getAddress(),
                        request.getId(),
                        request.getBloodGroup()
                );
                notificationService.sendNotification(requester, request.getId(), msg, "INFO");
            }
        }

        return matches;
    }

    // Expiry and screening filter: only screened, non-expired compatible units are returned.
    public List<BloodUnit> findAvailableBloodUnits(String requestedGroup, List<BloodUnit> units) {
        List<BloodUnit> available = new ArrayList<>();
        for (BloodUnit u : units) {
            if (u.isAvailable() && compatibility.canDonateTo(u.getBloodGroup(), requestedGroup)) {
                available.add(u);
            }
        }
        return available;
    }
}
