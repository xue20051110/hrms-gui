package com.cjlu.hrms.service;

import com.cjlu.hrms.dao.DepartmentDao;
import com.cjlu.hrms.dao.EmployeeDao;
import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.DataKind;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.exception.NotFoundException;
import com.cjlu.hrms.exception.ValidationException;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.util.IdGenerator;
import com.cjlu.hrms.util.Validator;

import java.util.List;
import java.util.Map;

/** Business rules for departments: unique name, no delete while staff are assigned. */
public class DepartmentService {

    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;
    private final EventBus eventBus;

    public DepartmentService(DepartmentDao departmentDao, EmployeeDao employeeDao, EventBus eventBus) {
        this.departmentDao = departmentDao;
        this.employeeDao = employeeDao;
        this.eventBus = eventBus;
    }

    public List<Department> findAll() {
        return departmentDao.findAll();
    }

    public Department findById(String id) {
        return departmentDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found: " + id));
    }

    public Department create(String name, String location, String description) {
        String cleanName = Validator.requireText(name, "Department name", 40);
        if (departmentDao.existsByName(cleanName, null)) {
            throw new ValidationException("A department named \"" + cleanName + "\" already exists.");
        }
        String id = IdGenerator.next("D", departmentDao.findAll().stream().map(Department::getId).toList());
        Department department = new Department(id, cleanName,
                Validator.optionalText(location, "Location", 60),
                Validator.optionalText(description, "Description", 200));
        departmentDao.insert(department);
        publish("CREATE", department, "Created department " + department.getName());
        return department;
    }

    public Department update(String id, String name, String location, String description) {
        Department existing = findById(id);
        String cleanName = Validator.requireText(name, "Department name", 40);
        if (departmentDao.existsByName(cleanName, id)) {
            throw new ValidationException("A department named \"" + cleanName + "\" already exists.");
        }
        existing.setName(cleanName);
        existing.setLocation(Validator.optionalText(location, "Location", 60));
        existing.setDescription(Validator.optionalText(description, "Description", 200));
        departmentDao.update(existing);
        publish("UPDATE", existing, "Updated department " + existing.getName());
        return existing;
    }

    public void delete(String id) {
        Department department = findById(id);
        int assigned = employeeDao.findByDepartmentId(id).size();
        if (assigned > 0) {
            throw new ValidationException(department.getName() + " still has " + assigned
                    + " employee(s). Move them to another department first.");
        }
        departmentDao.delete(id);
        publish("DELETE", department, "Deleted department " + department.getName());
    }

    public Map<String, Integer> headcountByDepartment() {
        return departmentDao.headcountByDepartment();
    }

    public int count() {
        return departmentDao.count();
    }

    private void publish(String action, Department department, String detail) {
        eventBus.publish(new DataChangedEvent(DataKind.DEPARTMENT, action,
                department.getId(), detail, Session.actor()));
    }
}