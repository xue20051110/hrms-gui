package com.cjlu.hrms.model;

import java.time.LocalDate;

/**
 * An employee who also receives a monthly bonus. Persisted in the same EMPLOYEE table,
 * distinguished by EMPLOYEE_TYPE = 'MANAGER', and rebuilt by the EmployeeFactory.
 */
public class Manager extends Employee {

    private double bonus;

    public Manager(String id,
                   String name,
                   String email,
                   String phone,
                   String employeeNo,
                   String departmentId,
                   String position,
                   double salary,
                   LocalDate hireDate,
                   double bonus) {
        super(id, name, email, phone, employeeNo, departmentId, position, salary, hireDate);
        this.bonus = bonus;
    }

    @Override
    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }

    @Override
    public boolean isManager() {
        return true;
    }

    @Override
    public double calculateMonthlyPay() {
        return getSalary() + bonus;
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}