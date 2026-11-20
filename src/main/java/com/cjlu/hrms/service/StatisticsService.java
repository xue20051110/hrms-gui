package com.cjlu.hrms.service;

import com.cjlu.hrms.dao.DepartmentDao;
import com.cjlu.hrms.dao.EmployeeDao;
import com.cjlu.hrms.model.Employee;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only workforce statistics shown on the dashboard and the statistics screen. */
public class StatisticsService {

    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;

    public StatisticsService(EmployeeDao employeeDao, DepartmentDao departmentDao) {
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;
    }

    public int employeeCount() {
        return employeeDao.count();
    }

    public int managerCount() {
        return employeeDao.countManagers();
    }

    public int departmentCount() {
        return departmentDao.count();
    }

    public double totalMonthlyPayroll() {
        return employeeDao.findAll().stream()
                .mapToDouble(Employee::calculateMonthlyPay)
                .sum();
    }

    public double averageSalary() {
        List<Employee> employees = employeeDao.findAll();
        if (employees.isEmpty()) {
            return 0.0;
        }
        return employees.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
    }

    /** Department name -> headcount, in department id order. */
    public Map<String, Integer> headcountByDepartmentName() {
        Map<String, Integer> counts = departmentDao.headcountByDepartment();
        Map<String, Integer> result = new LinkedHashMap<>();
        departmentDao.findAll().forEach(department ->
                result.put(department.getName(), counts.getOrDefault(department.getId(), 0)));
        return result;
    }

    /** Department name -> average base salary. */
    public Map<String, Double> averageSalaryByDepartmentName() {
        Map<String, double[]> totals = new LinkedHashMap<>();
        for (Employee employee : employeeDao.findAll()) {
            double[] pair = totals.computeIfAbsent(employee.getDepartmentId(),
                    key -> new double[]{0.0, 0.0});
            pair[0] += employee.getSalary();
            pair[1] += 1;
        }
        Map<String, Double> result = new LinkedHashMap<>();
        departmentDao.findAll().forEach(department -> {
            double[] pair = totals.get(department.getId());
            result.put(department.getName(), pair == null || pair[1] == 0 ? 0.0 : pair[0] / pair[1]);
        });
        return result;
    }
}