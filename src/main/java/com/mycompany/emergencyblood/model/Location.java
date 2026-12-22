package com.mycompany.emergencyblood.model;

import java.util.ArrayList;
import java.util.List;

public class Location {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private String country = "";
    private String city = "";
    private String area = "";
    private String streetAddress = "";
    private String address;
    private double latitude;
    private double longitude;

    public Location(String address, double latitude, double longitude) {
        this.address = address != null ? address.trim() : "";
        this.latitude = latitude;
        this.longitude = longitude;
        parseFromFormattedAddress(this.address);
    }

    public Location(String country, String city, String area, String streetAddress, double latitude, double longitude) {
        this.country = safe(country);
        this.city = safe(city);
        this.area = safe(area);
        this.streetAddress = safe(streetAddress);
        this.address = formatFullAddress(this.streetAddress, this.area, this.city, this.country);
        this.latitude = latitude;
        this.longitude = longitude;
    }

    private void parseFromFormattedAddress(String full) {
        if (full == null || full.isBlank()) {
            return;
        }
        String[] parts = full.split(",");
        if (parts.length >= 4) {
            this.streetAddress = parts[0].trim();
            this.area = parts[1].trim();
            this.city = parts[2].trim();
            this.country = parts[3].trim();
        } else if (parts.length == 3) {
            this.area = parts[0].trim();
            this.city = parts[1].trim();
            this.country = parts[2].trim();
        } else if (parts.length == 2) {
            this.area = parts[0].trim();
            this.city = parts[1].trim();
        } else {
            this.city = full.trim();
        }
    }

    public static String formatFullAddress(String streetAddress, String area, String city, String country) {
        List<String> parts = new ArrayList<>();
        if (streetAddress != null && !streetAddress.isBlank()) parts.add(streetAddress.trim());
        if (area != null && !area.isBlank()) parts.add(area.trim());
        if (city != null && !city.isBlank()) parts.add(city.trim());
        if (country != null && !country.isBlank()) parts.add(country.trim());
        return String.join(", ", parts);
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    // Haversine formula to calculate straight-line distance in kilometers.
    public double distanceTo(Location other) {
        if (other == null) {
            return Double.MAX_VALUE;
        }
        double latDiff = Math.toRadians(other.latitude - this.latitude);
        double lonDiff = Math.toRadians(other.longitude - this.longitude);
        double lat1 = Math.toRadians(this.latitude);
        double lat2 = Math.toRadians(other.longitude);
        lat2 = Math.toRadians(other.latitude);

        double a = Math.sin(latDiff / 2) * Math.sin(latDiff / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(lonDiff / 2) * Math.sin(lonDiff / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = safe(country);
        this.address = formatFullAddress(streetAddress, area, city, this.country);
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = safe(city);
        this.address = formatFullAddress(streetAddress, area, this.city, country);
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = safe(area);
        this.address = formatFullAddress(streetAddress, this.area, city, country);
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = safe(streetAddress);
        this.address = formatFullAddress(this.streetAddress, area, city, country);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = safe(address);
        parseFromFormattedAddress(this.address);
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return address + String.format(" (%.4f, %.4f)", latitude, longitude);
    }
}
