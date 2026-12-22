package com.mycompany.emergencyblood.model;

import java.util.ArrayList;
import java.util.List;

public abstract class User implements Verifiable, Notifiable {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String password;
    private Location location;
    private boolean verified = true;
    private final List<Notification> notifications = new ArrayList<>();

    public User() {}
    
    public User(int id, String name, String email, String phone, String password) {
        this.id = id; 
        this.name= name; 
        this.email= email; 
        this.phone= phone; 
        this.password= password;
    }
    
    public abstract String getRole();
    
    public void displayDetails() {
        System.out.println(id + " | " + name + " | " + email + " | " + getRole());
    }
    
    public int getId(){
        return id;
    } 
    public void setId(int id){
        this.id=id;
    }
    public String getName(){
        return name;
    } 
    public void setName(String name){
        this.name=name;
    }
    public String getEmail(){
        return email;
    } 
    public void setEmail(String email){
        this.email=email;
    }
    public String getPhone(){
        return phone;
    } 
    public void setPhone(String phone){
        this.phone=phone;
    }
    public String getPassword(){
        return password;
    } 
    public void setPassword(String password){
        this.password=password;
    }
    public Location getLocation(){
        return location;
    }
    public void setLocation(Location location){
        this.location=location;
    }
    @Override
    public boolean isVerified(){
        return verified;
    }
    @Override
    public void setVerified(boolean verified){
        this.verified=verified;
    }
    @Override
    public void receiveNotification(Notification notification){
        if(notification!=null) notifications.add(notification);
    }
    @Override
    public List<Notification> getNotifications(){
        return notifications;
    }
}
