package com.mycompany.emergencyblood.model;

public class DonationDrive {
    private int id; 
    private String title; 
    private String organizer; 
    private String date; 
    private String location; 
    private int capacity;
    
    public DonationDrive(int id, String title, String organizer, String date, String location, int capacity){
        this.id = id;
        this.title = title;
        this.organizer = organizer;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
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
    
    @Override public String toString(){
        return "#" + id + " | " + title + " | " + date + " | " + location + " | Capacity: " + capacity;
    }
}
