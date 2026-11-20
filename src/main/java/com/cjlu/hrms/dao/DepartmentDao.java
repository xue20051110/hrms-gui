package com.cjlu.hrms.dao;

import com.cjlu.hrms.model.Department;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data-access contract for departments. The service layer only sees this interface. */
public interface DepartmentDao {

    List<Department> findAll();

    Optional<Department> findById(String id);

    Optional<Department> findByName(String name);

    boolean existsByName(String name, String excludeId);

    void insert(Department department);

    void update(Department department);

    void delete(String id);

    int count();

    /** department id -> number of employees, computed by the database. */
    Map<String, Integer> headcountByDepartment();
}