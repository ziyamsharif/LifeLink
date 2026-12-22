package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.model.BloodRequest;
import com.mycompany.emergencyblood.model.Location;
import com.mycompany.emergencyblood.model.NormalUser;
import com.mycompany.emergencyblood.util.Database;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class RequestService {
    private final CompatibilityService compatibility = new CompatibilityService();
    private final EligibilityService eligibility = new EligibilityService();
    private final List<BloodRequest> requests = new ArrayList<>();

    public RequestService() {
        List<BloodRequest> loaded = Database.getRequests();
        if (!loaded.isEmpty()) {
            requests.addAll(loaded);
            return;
        }
        requests.add(new BloodRequest(
                1, "Emergency Family", "O+", 3, "CRITICAL",
                "Latifabad, Hyderabad", new Location("Latifabad, Hyderabad", 25.3679, 68.3526), 15.0));
        requests.add(new BloodRequest(
                2, "City Hospital", "A+", 2, "HIGH",
                "Saddar, Hyderabad", new Location("Saddar, Hyderabad", 25.3969, 68.3688), 10.0));
    }

    public void addRequest(BloodRequest r) {
        requests.add(r);
        Database.saveRequest(r);
    }

    public int nextId() {
        int max = 0;
        for (BloodRequest r : requests) {
            if (r.getId() > max) {
                max = r.getId();
            }
        }
        return max + 1;
    }

    // Method overloading: search by ID or by blood group.
    public BloodRequest findRequest(int id) {
        for (BloodRequest r : requests) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public List<BloodRequest> findRequest(String bloodGroup) {
        List<BloodRequest> result = new ArrayList<>();
        for (BloodRequest r : requests) {
            if (r.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<BloodRequest> getRequests() {
        return requests;
    }

    public List<BloodRequest> getRequestsByRequester(String requesterName) {
        List<BloodRequest> result = new ArrayList<>();
        for (BloodRequest r : requests) {
            if (r.getRequester().equalsIgnoreCase(requesterName)) {
                result.add(r);
            }
        }
        return result;
    }

    // PriorityQueue orders emergency requests using UrgencyLevel enum rank.
    public PriorityQueue<BloodRequest> getPrioritizedQueue() {
        PriorityQueue<BloodRequest> queue = new PriorityQueue<>(
                Comparator.comparingInt((BloodRequest r) -> r.getUrgencyEnum().getPriorityRank())
                        .thenComparingInt(BloodRequest::getId)
        );
        queue.addAll(requests);
        return queue;
    }

    public List<BloodRequest> getPrioritizedRequests() {
        PriorityQueue<BloodRequest> queue = getPrioritizedQueue();
        List<BloodRequest> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            ordered.add(queue.poll());
        }
        return ordered;
    }

    public List<BloodRequest> match(NormalUser donor) {
        List<BloodRequest> result = new ArrayList<>();
        for (BloodRequest r : getPrioritizedRequests()) {
            if (r.getRemainingUnits() > 0
                    && compatibility.canDonateTo(donor.getBloodGroup(), r.getBloodGroup())
                    && eligibility.isEligible(donor)) {
                result.add(r);
            }
        }
        return result;
    }

    public void commit(BloodRequest r, int units) {
        r.commit(units);
        Database.saveRequest(r);
    }

    public void confirm(BloodRequest r, int units) {
        r.confirm(units);
        Database.saveRequest(r);
    }
}
