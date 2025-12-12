package com.employee.service;

import com.employee.dao.DepartmentDAO;
import com.employee.dao.EmployeeDAO;
import com.employee.model.Department;
import com.employee.model.Employee;

import java.util.List;

public class EmployeeService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public void addEmployee(Employee e, String username) throws Exception { 
        employeeDAO.add(e, username); 
    }

    public List<Employee> listAll(int page, int pageSize) throws Exception { 
        return employeeDAO.listAll(page,pageSize); 
    }

    public Employee findById(int id) throws Exception { 
        return employeeDAO.findById(id); 
    }

    public void updateSalary(int id, double salary, String username) throws Exception { 
        employeeDAO.updateSalary(id,salary,username); 
    }

    public void delete(int id, String username) throws Exception { 
        employeeDAO.delete(id,username); 
    }

    public void transferSalary(int fromId,int toId,double amount,String username) throws Exception { 
        employeeDAO.transferSalary(fromId,toId,amount,username); 
    }

    public List<Department> listDepartments() { 
        return departmentDAO.listAll(); 
    }
}
