package com.mycompany.emergencyblood.model;

import java.util.ArrayList;
import java.util.List;

public class NormalUser extends User {
    private String bloodGroup;
    private boolean available;
    private int donations;
    private String lastDonationDate;
    private final List<Donation> donationHistory = new ArrayList<>();
    private final List<MedicalRestriction> restrictions = new ArrayList<>();

    public NormalUser() { 
        super(); 
    }
    public NormalUser(int id,String name,String email,String phone,String password,String bloodGroup) {
        super(id,name,email,phone,password); 
        this.bloodGroup = bloodGroup;
    }
    
    @Override public String getRole(){ 
        return "NORMAL_USER"; 
    }
    @Override public void displayDetails(){ 
        super.displayDetails(); 
        System.out.println("Blood Group: "+bloodGroup); 
    }
    
    public String getBloodGroup(){
        return bloodGroup;
    } 
    public void setBloodGroup(String bloodGrp){
        bloodGroup = bloodGrp;
    }
    public boolean isAvailable(){
        return available;
    } 
    public void setAvailable(boolean Avble){
        available = Avble;
    }
    public int getDonations(){
        return donations;
    } 
    public void setDonations(int don){
        donations = don;
    }
    public String getLastDonationDate(){
        return lastDonationDate;
    } 
    public void setLastDonationDate(String lstDon){
        lastDonationDate = lstDon;
    }
    public List<Donation> getDonationHistory(){
        return donationHistory;
    }
    public void addDonation(Donation donation){
        if(donation!=null){
            donationHistory.add(donation);
            donations = donationHistory.size();
            lastDonationDate = donation.getDate();
        }
    }
    public List<MedicalRestriction> getRestrictions(){
        return restrictions;
    }
    public void addRestriction(MedicalRestriction restriction){
        if(restriction!=null){
            restrictions.add(restriction);
        }
    }
}
