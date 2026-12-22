package com.mycompany.emergencyblood.model;

public class Organization extends User {
    private String organizationName;
    
    public Organization(int id,String name,String email,String phone,String password,String organizationName){
        super(id,name,email,phone,password); 
        this.organizationName = organizationName;
    }
    
    @Override public String getRole(){
        return "ORGANIZATION";
    }
    
    public String getOrganizationName(){
        return organizationName;
    }

    public void setOrganizationName(String organizationName){
        this.organizationName = organizationName;
    }
}
