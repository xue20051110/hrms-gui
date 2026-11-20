package com.cjlu.hrms.model;

/**
 * Common state shared by every person in the system.
 *
 * <p>Abstract class: the concrete roles (Employee, Manager) supply {@link #getRole()} and
 * the salary calculation, which is the polymorphism the payroll report relies on.</p>
 */
public abstract class Person {

    private final String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Human readable role, also persisted in the EMPLOYEE_TYPE column. */
    public abstract String getRole();
}