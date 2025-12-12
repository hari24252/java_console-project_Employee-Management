package com.employee;

import com.employee.model.Employee;
import com.employee.model.User;
import com.employee.service.AuthService;
import com.employee.service.EmployeeService;
import com.employee.util.CSVExporter;
import com.employee.util.InputUtil;

import java.util.List;

public class MainApp {
    private static final AuthService auth = new AuthService();
    private static final EmployeeService service = new EmployeeService();
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Enterprise Employee Management (Console) ===");
        while (true) {
            if (currentUser==null) loginMenu();
            else mainMenu();
        }
    }

    private static void loginMenu() {
        System.out.println("\n--- Login ---");
        String u = InputUtil.nextLine("Username: ");
        String p = InputUtil.nextLine("Password: ");
        User user = auth.login(u,p);
        if (user==null) { System.out.println("Invalid credentials."); return; }
        currentUser = user;
        System.out.println("Welcome " + currentUser.getUsername() + " [" + currentUser.getRole() + "]");
    }

    private static void mainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add employee");
        System.out.println("2. List employees (paginated)");
        System.out.println("3. View employee by ID");
        System.out.println("4. Update salary");
        System.out.println("5. Delete employee");
        System.out.println("6. Transfer salary (transactional)");
        System.out.println("7. Export current page to CSV");
        System.out.println("8. List departments");
        System.out.println("9. Logout");
        System.out.println("0. Exit");
        int choice = InputUtil.nextInt("Choice: ");
        try {
            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> listEmployees();
                case 3 -> viewById();
                case 4 -> updateSalary();
                case 5 -> deleteEmployee();
                case 6 -> transferSalary();
                case 7 -> exportCsv();
                case 8 -> listDepartments();
                case 9 -> { currentUser = null; System.out.println("Logged out."); }
                case 0 -> { System.out.println("Bye"); System.exit(0); }
                default -> System.out.println("Invalid");
            }
        } catch (Exception e) { System.out.println("Operation failed: " + e.getMessage()); e.printStackTrace(); }
    }

    // local state for last page
    private static List<Employee> lastList;
    private static int lastPage = 1, lastPageSize = 5;

    private static void addEmployee() throws Exception {
        if (!isAdmin()) { System.out.println("Only admin can add."); return; }
        Employee e = new Employee();
        e.setName(InputUtil.nextLine("Name: "));
        e.setAge(InputUtil.nextInt("Age: "));
        e.setSalary(InputUtil.nextDouble("Salary: "));
        String deptId = InputUtil.nextLine("Department ID (blank for none): ");
        if (!deptId.isBlank()) e.setDepartmentId(Integer.parseInt(deptId));
        service.addEmployee(e, currentUser.getUsername());
        System.out.println("Added.");
    }

    private static void listEmployees() throws Exception {
        lastPage = InputUtil.nextInt("Page (1..): ");
        lastPageSize = InputUtil.nextInt("Page size: ");
        lastList = service.listAll(lastPage,lastPageSize);
        System.out.println("\n--- Employees (page "+lastPage+") ---");
        for (Employee e : lastList) System.out.println(e);
    }

    private static void viewById() throws Exception {
        int id = InputUtil.nextInt("ID: ");
        Employee e = service.findById(id);
        if (e==null) System.out.println("Not found");
        else System.out.println(e);
    }

    private static void updateSalary() throws Exception {
        if (!isAdmin()) { System.out.println("Only admin can update."); return; }
        int id = InputUtil.nextInt("ID: ");
        double s = InputUtil.nextDouble("New salary: ");
        service.updateSalary(id,s,currentUser.getUsername());
        System.out.println("Updated.");
    }

    private static void deleteEmployee() throws Exception {
        if (!isAdmin()) { System.out.println("Only admin can delete."); return; }
        int id = InputUtil.nextInt("ID: ");
        service.delete(id,currentUser.getUsername());
        System.out.println("Deleted.");
    }

    private static void transferSalary() throws Exception {
        if (!isAdmin()) { System.out.println("Only admin can transfer."); return; }
        int f = InputUtil.nextInt("From ID: ");
        int t = InputUtil.nextInt("To ID: ");
        double amt = InputUtil.nextDouble("Amount: ");
        service.transferSalary(f,t,amt,currentUser.getUsername());
        System.out.println("Transfer complete.");
    }

    private static void exportCsv() throws Exception {
        if (lastList==null || lastList.isEmpty()) { System.out.println("No page loaded."); return; }
        String path = InputUtil.nextLine("Enter path to save CSV (e.g. /home/hariharan/emps.csv): ");
        CSVExporter.exportEmployees(lastList, path);
        System.out.println("Exported to " + path);
    }

    private static void listDepartments() {
        var deps = service.listDepartments();
        System.out.println("--- Departments ---");
        deps.forEach(System.out::println);
    }

    private static boolean isAdmin() { return currentUser!=null && "ADMIN".equalsIgnoreCase(currentUser.getRole()); }
}
