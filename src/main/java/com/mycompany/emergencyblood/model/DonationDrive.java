package com.mycompany.emergencyblood.model;

public class DonationDrive {
    private int id; 
    private String title; 
    private String organizer; 
    private String date; 
    private String location; 
    private int capacity;
    private String organizerEmail = "";
    
    public DonationDrive(int id, String title, String organizer, String date, String location, int capacity){
        this(id, title, organizer, date, location, capacity, "");
    }

    public DonationDrive(int id, String title, String organizer, String date, String location, int capacity, String organizerEmail){
        this.id = id;
        this.title = title;
        this.organizer = organizer;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
        this.organizerEmail = organizerEmail != null ? organizerEmail.trim() : "";
    }
    
    public int getId(){
        return id;
    } 
    
    public String getTitle(){
        return title;
    } 
    
    public String getOrganizer(){
        return organizer;
    } 
    
    public String getDate(){
        return date;
    } 
    
    public String getLocation(){
        return location;
    } 
    
    public int getCapacity(){
        return capacity;
    }

    public String getOrganizerEmail(){
        return organizerEmail;
    }

    public void setOrganizerEmail(String organizerEmail){
        this.organizerEmail = organizerEmail != null ? organizerEmail.trim() : "";
    }
    
    @Override public String toString(){
        return "#" + id + " | " + title + " | " + date + " | " + location + " | Capacity: " + capacity;
    }
}
