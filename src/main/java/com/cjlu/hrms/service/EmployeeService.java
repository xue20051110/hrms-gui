package com.cjlu.hrms.service;

import com.cjlu.hrms.dao.DepartmentDao;
import com.cjlu.hrms.dao.EmployeeDao;
import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.DataKind;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.exception.NotFoundException;
import com.cjlu.hrms.exception.ValidationException;
import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.model.Manager;
import com.cjlu.hrms.util.IdGenerator;
import com.cjlu.hrms.util.Validator;

import java.time.LocalDate;
import java.util.List;

/**
 * Business rules for employees. Every rule a dialog could get wrong (duplicate email, negative
 * salary, future hire date, missing department) is enforced here, so the GUI stays thin.
 */
public class EmployeeService {

    private static final LocalDate EARLIEST_HIRE_DATE = LocalDate.of(1950, 1, 1);

    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;
    private final EventBus eventBus;

    public EmployeeService(EmployeeDao employeeDao, DepartmentDao departmentDao, EventBus eventBus) {
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;
        this.eventBus = eventBus;
    }

    public List<Employee> findAll() {
        return employeeDao.findAll();
    }

    public Employee findById(String id) {
        return employeeDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + id));
    }

    public List<Employee> search(String keyword, String departmentId) {
        return employeeDao.search(keyword, departmentId);
    }

    public Employee create(EmployeeDraft draft) {
        String name = Validator.requireText(draft.getName(), "Name", 40);
        String email = Validator.requireEmail(draft.getEmail());
        String phone = Validator.optionalText(draft.getPhone(), "Phone", 20);
        String position = Validator.requireText(draft.getPosition(), "Position", 40);
        requireDepartment(draft.getDepartmentId());
        requireSalary(draft.getSalary());
        requireHireDate(draft.getHireDate());
        double bonus = draft.isManager() ? requireBonus(draft.getBonus()) : 0.0;
        if (employeeDao.existsByEmail(email, null)) {
            throw new ValidationException("Email " + email + " is already used by another employee.");
        }

        List<String> ids = employeeDao.findAllIds();
        String id = IdGenerator.next("E", ids);
        String employeeNo = "EMP" + id.substring(1);

        Employee employee = draft.isManager()
                ? new Manager(id, name, email, phone, employeeNo, draft.getDepartmentId(),
                position, draft.getSalary(), draft.getHireDate(), bonus)
                : new Employee(id, name, email, phone, employeeNo, draft.getDepartmentId(),
                position, draft.getSalary(), draft.getHireDate());
        employeeDao.insert(employee);
        publish("CREATE", employee, "Added " + employee.getEmployeeNo() + " " + employee.getName());
        return employee;
    }

    public Employee update(String id, EmployeeDraft draft) {
        Employee existing = findById(id);
        String name = Validator.requireText(draft.getName(), "Name", 40);
        String email = Validator.requireEmail(draft.getEmail());
        String phone = Validator.optionalText(draft.getPhone(), "Phone", 20);
        String position = Validator.requireText(draft.getPosition(), "Position", 40);
        requireDepartment(draft.getDepartmentId());
        requireSalary(draft.getSalary());
        requireHireDate(draft.getHireDate());
        double bonus = draft.isManager() ? requireBonus(draft.getBonus()) : 0.0;
        if (employeeDao.existsByEmail(email, id)) {
            throw new ValidationException("Email " + email + " is already used by another employee.");
        }

        Employee changed = draft.isManager()
                ? new Manager(existing.getId(), name, email, phone, existing.getEmployeeNo(),
                draft.getDepartmentId(), position, draft.getSalary(), draft.getHireDate(), bonus)
                : new Employee(existing.getId(), name, email, phone, existing.getEmployeeNo(),
                draft.getDepartmentId(), position, draft.getSalary(), draft.getHireDate());
        employeeDao.update(changed);
        // Re-read so the returned object always matches what is stored (including the new type).
        Employee updated = findById(id);
        publish("UPDATE", updated, "Updated " + updated.getEmployeeNo() + " " + updated.getName());
        return updated;
    }

    public Employee assignDepartment(String employeeId, String departmentId) {
        Employee employee = findById(employeeId);
        requireDepartment(departmentId);
        if (departmentId.equals(employee.getDepartmentId())) {
            throw new ValidationException(employee.getName() + " is already in that department.");
        }
        employee.setDepartmentId(departmentId);
        employeeDao.update(employee);
        publish("UPDATE", employee, "Moved " + employee.getEmployeeNo()
                + " to department " + departmentId);
        return employee;
    }

    public void delete(String id) {
        Employee employee = findById(id);
        employeeDao.delete(id);
        publish("DELETE", employee, "Removed " + employee.getEmployeeNo() + " " + employee.getName());
    }

    private void requireDepartment(String departmentId) {
        if (departmentId == null || departmentId.isBlank()
                || departmentDao.findById(departmentId).isEmpty()) {
            throw new ValidationException("Choose an existing department.");
        }
    }

    private void requireSalary(double salary) {
        if (Double.isNaN(salary) || salary < 0) {
            throw new ValidationException("Salary must not be negative.");
        }
        if (salary > 1_000_000) {
            throw new ValidationException("Salary is unrealistically large.");
        }
    }

    private double requireBonus(double bonus) {
        if (Double.isNaN(bonus) || bonus < 0) {
            throw new ValidationException("Manager bonus must not be negative.");
        }
        if (bonus > 1_000_000) {
            throw new ValidationException("Manager bonus is unrealistically large.");
        }
        return bonus;
    }

    private void requireHireDate(LocalDate hireDate) {
        if (hireDate == null) {
            throw new ValidationException("Hire date is required.");
        }
        if (hireDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Hire date cannot be in the future.");
        }
        if (hireDate.isBefore(EARLIEST_HIRE_DATE)) {
            throw new ValidationException("Hire date looks wrong (before 1950).");
        }
    }

    private void publish(String action, Employee employee, String detail) {
        eventBus.publish(new DataChangedEvent(DataKind.EMPLOYEE, action,
                employee.getId(), detail, Session.actor()));
    }
}