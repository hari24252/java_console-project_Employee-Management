package com.employee.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;
    public User() {}
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getUsername(){return username;} public void setUsername(String u){this.username=u;}
    public String getPassword(){return password;} public void setPassword(String p){this.password=p;}
    public String getRole(){return role;} public void setRole(String r){this.role=r;}
    @Override public String toString(){ return id+" | "+username+" | role:"+role; }
}
