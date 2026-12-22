package com.mycompany.emergencyblood.model;

public class BloodBank extends Organization {
    public BloodBank(int id,String name,String email,String phone,String password,String organizationName){
        super(id,name,email,phone,password,organizationName);
    }
    
    @Override public String getRole(){
        return "BLOOD_BANK";
    }
}
