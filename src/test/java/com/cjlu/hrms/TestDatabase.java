package com.cjlu.hrms;

import com.cjlu.hrms.dao.DaoFactory;
import com.cjlu.hrms.db.DriverManagerDataSource;
import com.cjlu.hrms.db.SchemaInitializer;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.service.AuditService;
import com.cjlu.hrms.service.AuthService;
import com.cjlu.hrms.service.DepartmentService;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.service.StatisticsService;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Test fixture: a private in-memory Derby database with the real schema and real DAOs.
 *
 * <p>Each test gets its own database name, so tests never see each other's rows and no data files
 * are written to disk.</p>
 */
public final class TestDatabase implements AutoCloseable {

    private final String name;
    private final DriverManagerDataSource dataSource;
    private final EventBus eventBus = new EventBus();

    public final DaoFactory daos;
    public final DepartmentService departments;
    public final EmployeeService employees;
    public final StatisticsService statistics;
    public final AuditService audit;
    public final AuthService auth;

    private TestDatabase(String name) throws SQLException {
        this.name = name;
        this.dataSource = new DriverManagerDataSource(
                "jdbc:derby:memory:" + name + ";create=true");
        SchemaInitializer.initialize(dataSource);
        this.daos = DaoFactory.create(dataSource);
        this.audit = new AuditService(daos.audit(), eventBus);
        this.departments = new DepartmentService(daos.departments(), daos.employees(), eventBus);
        this.employees = new EmployeeService(daos.employees(), daos.departments(), eventBus);
        this.statistics = new StatisticsService(daos.employees(), daos.departments());
        this.auth = new AuthService(daos.users());
    }

    public static TestDatabase create() {
        try {
            return new TestDatabase("hrms_test_" + System.nanoTime());
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot create the in-memory test database", e);
        }
    }

    public DriverManagerDataSource dataSource() {
        return dataSource;
    }

    public EventBus eventBus() {
        return eventBus;
    }

    @Override
    public void close() {
        try {
            DriverManager.getConnection("jdbc:derby:memory:" + name + ";drop=true");
        } catch (SQLException ignored) {
            // Derby reports a successful in-memory drop as an exception as well.
        }
    }
}