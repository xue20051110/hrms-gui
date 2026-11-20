package com.cjlu.hrms.service;

import java.time.LocalDate;

/**
 * The form data for one employee, collected by the dialog before any business rule runs.
 *
 * <p>Builder pattern: the dialog fills eight optional fields in any order and the draft stays
 * immutable once built, so a half-filled form can never reach the service by accident.</p>
 */
public final class EmployeeDraft {

    private final String name;
    private final String email;
    private final String phone;
    private final String departmentId;
    private final String position;
    private final double salary;
    private final LocalDate hireDate;
    private final boolean manager;
    private final double bonus;

    private EmployeeDraft(Builder builder) {
        this.name = builder.name;
        this.email = builder.email;
        this.phone = builder.phone;
        this.departmentId = builder.departmentId;
        this.position = builder.position;
        this.salary = builder.salary;
        this.hireDate = builder.hireDate;
        this.manager = builder.manager;
        this.bonus = builder.bonus;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getPosition() {
        return position;
    }

    public double getSalary() {
        return salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public boolean isManager() {
        return manager;
    }

    public double getBonus() {
        return bonus;
    }

    public static final class Builder {

        private String name;
        private String email;
        private String phone;
        private String departmentId;
        private String position;
        private double salary;
        private LocalDate hireDate;
        private boolean manager;
        private double bonus;

        public Builder name(String value) {
            this.name = value;
            return this;
        }

        public Builder email(String value) {
            this.email = value;
            return this;
        }

        public Builder phone(String value) {
            this.phone = value;
            return this;
        }

        public Builder departmentId(String value) {
            this.departmentId = value;
            return this;
        }

        public Builder position(String value) {
            this.position = value;
            return this;
        }

        public Builder salary(double value) {
            this.salary = value;
            return this;
        }

        public Builder hireDate(LocalDate value) {
            this.hireDate = value;
            return this;
        }

        public Builder manager(boolean value) {
            this.manager = value;
            return this;
        }

        public Builder bonus(double value) {
            this.bonus = value;
            return this;
        }

        public EmployeeDraft build() {
            return new EmployeeDraft(this);
        }
    }
}