package com.cjlu.hrms.dao;

import com.cjlu.hrms.model.Employee;

import java.util.List;
import java.util.Optional;

/** Data-access contract for employees (both plain employees and managers). */
public interface EmployeeDao {

    List<Employee> findAll();

    Optional<Employee> findById(String id);

    Optional<Employee> findByEmployeeNo(String employeeNo);

    List<Employee> search(String keyword, String departmentId);

    List<Employee> findByDepartmentId(String departmentId);

    boolean existsByEmail(String email, String excludeId);

    void insert(Employee employee);

    void update(Employee employee);

    void delete(String id);

    int count();

    int countManagers();

    /** All ids, so the service can generate the next E### key. */
    List<String> findAllIds();
}