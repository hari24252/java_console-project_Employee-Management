package com.employee.util;

import com.employee.model.Employee;

import java.io.FileWriter;
import java.util.List;

public class CSVExporter {
    public static void exportEmployees(List<Employee> list, String path) throws Exception {
        try (FileWriter fw = new FileWriter(path)) {
            fw.write("id,name,age,salary,department_id,created_at\n");
            for (Employee e : list) {
                fw.write(String.format("%d,%s,%d,%.2f,%s,%s\n",
                        e.getId(),
                        e.getName().replace(",", " "),
                        e.getAge(),
                        e.getSalary(),
                        e.getDepartmentId()==null?"":e.getDepartmentId(),
                        e.getCreatedAt()));
            }
        }
    }
}
