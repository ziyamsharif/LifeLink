package com.mycompany.emergencyblood.model;

public class Donation {
    private int requestId;
    private String date;
    private String bloodGroup;
    private int units;
    private String location;

    public Donation(int requestId, String date, String bloodGroup, int units, String location) {
        this.requestId = requestId;
        this.date = date;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.location = location;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getDate() {
        return date;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getUnits() {
        return units;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return date + " | Request #" + requestId + " | " + bloodGroup + " | Units: " + units + " | Location: " + location;
    }
}
