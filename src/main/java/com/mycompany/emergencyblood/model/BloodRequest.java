package com.mycompany.emergencyblood.model;

public class BloodRequest {
    private int id;
    private String requester;
    private BloodGroup bloodGroupEnum;
    private int requiredUnits;
    private int committedUnits;
    private int confirmedUnits;
    private UrgencyLevel urgencyEnum = UrgencyLevel.LOW;
    private String city;
    private RequestStatus statusEnum = RequestStatus.SUBMITTED;
    private Location location;
    private double searchRadiusKm;

    public BloodRequest() {}

    public BloodRequest(int id, String requester, String bloodGroup, int requiredUnits, String urgency, String city) {
        this.id = id;
        this.requester = requester;
        this.bloodGroupEnum = BloodGroup.fromLabel(bloodGroup);
        this.requiredUnits = requiredUnits;
        this.urgencyEnum = UrgencyLevel.fromLabel(urgency);
        this.city = city;
        this.statusEnum = RequestStatus.SUBMITTED;
    }

    public BloodRequest(int id, String requester, String bloodGroup, int requiredUnits, String urgency,
                        String city, Location location, double searchRadiusKm) {
        this(id, requester, bloodGroup, requiredUnits, urgency, city);
        this.location = location;
        this.searchRadiusKm = searchRadiusKm;
    }

    public int getRemainingUnits() {
        return requiredUnits - committedUnits;
    }

    public void commit(int units) {
        if (units > 0 && units <= getRemainingUnits()) {
            committedUnits += units;
        }
    }

    public void confirm(int units) {
        if (units > 0 && units <= committedUnits - confirmedUnits) {
            confirmedUnits += units;
        }
    }

    public void setCommittedUnits(int committedUnits) {
        if (committedUnits >= 0 && committedUnits <= requiredUnits) {
            this.committedUnits = committedUnits;
        }
    }

    public void setConfirmedUnits(int confirmedUnits) {
        if (confirmedUnits >= 0 && confirmedUnits <= committedUnits) {
            this.confirmedUnits = confirmedUnits;
        }
    }

    public String getStatus() {
        return statusEnum.name();
    }

    public RequestStatus getStatusEnum() {
        return statusEnum;
    }

    public void setStatus(String v) {
        this.statusEnum = RequestStatus.fromLabel(v);
    }

    public void setStatus(RequestStatus status) {
        if (status != null) {
            this.statusEnum = status;
        }
    }

    public int getId() {
        return id;
    }

    public String getRequester() {
        return requester;
    }

    public String getBloodGroup() {
        return bloodGroupEnum != null ? bloodGroupEnum.getLabel() : "";
    }

    public BloodGroup getBloodGroupEnum() {
        return bloodGroupEnum;
    }

    public int getRequiredUnits() {
        return requiredUnits;
    }

    public int getCommittedUnits() {
        return committedUnits;
    }

    public int getConfirmedUnits() {
        return confirmedUnits;
    }

    public String getUrgency() {
        return urgencyEnum.name();
    }

    public UrgencyLevel getUrgencyEnum() {
        return urgencyEnum;
    }

    public String getCity() {
        return city;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public double getSearchRadiusKm() {
        return searchRadiusKm;
    }

    public void setSearchRadiusKm(double searchRadiusKm) {
        this.searchRadiusKm = searchRadiusKm;
    }

    @Override
    public String toString() {
        return "#" + id + " | " + getBloodGroup() + " | Need: " + requiredUnits
                + " | Remaining: " + getRemainingUnits()
                + " | " + urgencyEnum
                + " | " + city + (searchRadiusKm > 0 ? " (" + searchRadiusKm + " km)" : "")
                + " | " + statusEnum;
    }
}
