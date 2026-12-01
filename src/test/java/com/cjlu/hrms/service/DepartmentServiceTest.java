package com.cjlu.hrms.service;

import com.cjlu.hrms.TestDatabase;
import com.cjlu.hrms.exception.ValidationException;
import com.cjlu.hrms.model.Department;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Referential-integrity rules that make the department/employee relationship safe. */
public class DepartmentServiceTest {

    private TestDatabase db;
    private DepartmentService departments;
    private EmployeeService employees;

    @Before
    public void setUp() {
        db = TestDatabase.create();
        departments = db.departments;
        employees = db.employees;
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void duplicateNameIsRejectedIgnoringCase() {
        departments.create("Engineering", "HQ 5F", "");
        ValidationException error = assertThrows(ValidationException.class,
                () -> departments.create("engineering", "HQ 6F", ""));
        assertTrue(error.getMessage().contains("already exists"));
    }

    /** The database has a foreign key, but the service must explain the problem to the user first. */
    @Test
    public void departmentWithEmployeesCannotBeDeleted() {
        Department engineering = departments.create("Engineering", "HQ 5F", "");
        employees.create(EmployeeDraft.builder()
                .name("Alice").email("alice@example.com").departmentId(engineering.getId())
                .position("Developer").salary(12000).hireDate(LocalDate.of(2022, 1, 1)).build());

        ValidationException error = assertThrows(ValidationException.class,
                () -> departments.delete(engineering.getId()));
        assertTrue(error.getMessage().contains("employee"));
        assertEquals(1, departments.count());
    }

    @Test
    public void emptyDepartmentCanBeDeleted() {
        Department finance = departments.create("Finance", "HQ 2F", "");
        departments.delete(finance.getId());
        assertEquals(0, departments.count());
    }

    @Test
    public void updateRenamesDepartment() {
        Department department = departments.create("Engineering", "HQ 5F", "");
        departments.update(department.getId(), "Software Engineering", "HQ 6F", "New name");
        assertEquals("Software Engineering",
                departments.findById(department.getId()).getName());
    }
}