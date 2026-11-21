package com.cjlu.hrms.config;

import com.cjlu.hrms.dao.DepartmentDao;
import com.cjlu.hrms.dao.EmployeeDao;
import com.cjlu.hrms.dao.UserDao;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.model.Manager;
import com.cjlu.hrms.model.User;
import com.cjlu.hrms.util.Passwords;

import java.time.LocalDate;

/**
 * Fills an empty database with a small, realistic data set plus the administrator account,
 * so the application is demonstrable on the very first run.
 */
public final class SeedData {

    private SeedData() {
    }

    public static void seed(DepartmentDao departmentDao, EmployeeDao employeeDao, UserDao userDao) {
        if (departmentDao.count() == 0) {
            departmentDao.insert(new Department("D001", "Human Resources", "HQ 3F",
                    "Recruitment, payroll and employee relations"));
            departmentDao.insert(new Department("D002", "Engineering", "HQ 5F",
                    "Product design and software development"));
            departmentDao.insert(new Department("D003", "Finance", "HQ 2F",
                    "Budgeting, accounting and reporting"));
        }
        if (employeeDao.count() == 0) {
            employeeDao.insert(new Manager("E001", "Alice Chen", "alice.chen@example.com",
                    "13800000001", "EMP001", "D002", "Engineering Manager", 18000,
                    LocalDate.of(2021, 3, 1), 3000));
            employeeDao.insert(new Employee("E002", "Bob Li", "bob.li@example.com",
                    "13800000002", "EMP002", "D002", "Java Developer", 12000,
                    LocalDate.of(2022, 7, 11)));
            employeeDao.insert(new Employee("E003", "Carol Wang", "carol.wang@example.com",
                    "13800000003", "EMP003", "D001", "HR Specialist", 9000,
                    LocalDate.of(2023, 1, 9)));
            employeeDao.insert(new Employee("E004", "David Zhao", "david.zhao@example.com",
                    "13800000004", "EMP004", "D003", "Accountant", 10000,
                    LocalDate.of(2020, 9, 14)));
        }
        if (userDao.count() == 0) {
            String salt = Passwords.newSalt();
            userDao.insert(new User(AppConfig.adminUsername(), "System Administrator", "ADMIN",
                    salt, Passwords.hash("admin123", salt)));
        }
    }
}