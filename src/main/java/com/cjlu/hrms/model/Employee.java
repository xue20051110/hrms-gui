package com.cjlu.hrms.model;

import java.time.LocalDate;

/**
 * A regular member of staff. {@link Manager} specialises this class by adding a bonus,
 * which is the inheritance/polymorphism pair the payroll total is built on.
 */
public class Employee extends Person implements Payable {

    private final String employeeNo;
    private String departmentId;
    private String position;
    private double salary;
    private LocalDate hireDate;

    public Employee(String id,
                    String name,
                    String email,
                    String phone,
                    String employeeNo,
                    String departmentId,
                    String position,
                    double salary,
                    LocalDate hireDate) {
        super(id, name, email, phone);
        this.employeeNo = employeeNo;
        this.departmentId = departmentId;
        this.position = position;
        this.salary = salary;
        this.hireDate = hireDate;
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    /** Extra monthly amount paid on top of the base salary (0 for a plain employee). */
    public double getBonus() {
        return 0.0;
    }

    /** True when this record is stored with EMPLOYEE_TYPE = MANAGER. */
    public boolean isManager() {
        return false;
    }

    @Override
    public double calculateMonthlyPay() {
        return salary;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public String toString() {
        return employeeNo + " " + getName();
    }
}