package com.cjlu.hrms.dao;

import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.model.Manager;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Factory that decides which concrete Person subclass a database row becomes.
 *
 * <p>The EMPLOYEE table stores both roles; without this factory the DAO would need an
 * if/else in every query, which is exactly the duplication the pattern removes.</p>
 */
public final class EmployeeFactory {

    private EmployeeFactory() {
    }

    public static Employee fromRow(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString("id");
        String name = resultSet.getString("name");
        String email = resultSet.getString("email");
        String phone = resultSet.getString("phone");
        String employeeNo = resultSet.getString("employee_no");
        String departmentId = resultSet.getString("department_id");
        String position = resultSet.getString("position");
        double salary = resultSet.getBigDecimal("salary").doubleValue();
        LocalDate hireDate = resultSet.getDate("hire_date").toLocalDate();
        String type = resultSet.getString("employee_type");
        if ("MANAGER".equalsIgnoreCase(type)) {
            double bonus = resultSet.getBigDecimal("bonus") == null
                    ? 0.0
                    : resultSet.getBigDecimal("bonus").doubleValue();
            return new Manager(id, name, email, phone, employeeNo, departmentId,
                    position, salary, hireDate, bonus);
        }
        return new Employee(id, name, email, phone, employeeNo, departmentId,
                position, salary, hireDate);
    }
}