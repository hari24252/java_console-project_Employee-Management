package com.employee.model;

import java.sql.Timestamp;

public class Employee {
    private int id;
    private String name;
    private int age;
    private double salary;
    private Integer departmentId;
    private Timestamp createdAt;

    public Employee() {}
    // getters & setters
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public int getAge(){return age;} public void setAge(int age){this.age=age;}
    public double getSalary(){return salary;} public void setSalary(double salary){this.salary=salary;}
    public Integer getDepartmentId(){return departmentId;} public void setDepartmentId(Integer departmentId){this.departmentId=departmentId;}
    public Timestamp getCreatedAt(){return createdAt;} public void setCreatedAt(Timestamp t){this.createdAt=t;}
    @Override public String toString(){
        return id+" | "+name+" | age:"+age+" | salary:"+salary+" | dept:"+departmentId+" | created:"+createdAt;
    }
}
