package com.cjlu.hrms;

import com.cjlu.hrms.config.SeedData;
import com.cjlu.hrms.dao.DaoFactory;
import com.cjlu.hrms.db.DatabaseManager;
import com.cjlu.hrms.db.SchemaInitializer;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.service.AuditService;
import com.cjlu.hrms.service.AuthService;
import com.cjlu.hrms.service.DepartmentService;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.service.StatisticsService;

import java.sql.SQLException;

/**
 * Composition root: the only place that knows the concrete Derby classes.
 *
 * <p>The screens receive ready-made services, which keeps the GUI free of JDBC and of the wiring
 * order (schema -> DAOs -> services -> seed -> window).</p>
 */
public final class AppContext {

    private final DatabaseManager databaseManager;
    private final AuthService authService;
    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final StatisticsService statisticsService;
    private final AuditService auditService;

    private AppContext(DatabaseManager databaseManager,
                       AuthService authService,
                       DepartmentService departmentService,
                       EmployeeService employeeService,
                       StatisticsService statisticsService,
                       AuditService auditService) {
        this.databaseManager = databaseManager;
        this.authService = authService;
        this.departmentService = departmentService;
        this.employeeService = employeeService;
        this.statisticsService = statisticsService;
        this.auditService = auditService;
    }

    public static AppContext bootstrap() throws SQLException {
        DatabaseManager databaseManager = DatabaseManager.getInstance();
        SchemaInitializer.initialize(databaseManager.getDataSource());

        DaoFactory daos = DaoFactory.create(databaseManager.getDataSource());
        EventBus eventBus = EventBus.getInstance();

        AuditService auditService = new AuditService(daos.audit(), eventBus);
        DepartmentService departmentService =
                new DepartmentService(daos.departments(), daos.employees(), eventBus);
        EmployeeService employeeService =
                new EmployeeService(daos.employees(), daos.departments(), eventBus);
        AuthService authService = new AuthService(daos.users());
        StatisticsService statisticsService =
                new StatisticsService(daos.employees(), daos.departments());

        SeedData.seed(daos.departments(), daos.employees(), daos.users());

        return new AppContext(databaseManager, authService, departmentService,
                employeeService, statisticsService, auditService);
    }

    public AuthService authService() {
        return authService;
    }

    public DepartmentService departmentService() {
        return departmentService;
    }

    public EmployeeService employeeService() {
        return employeeService;
    }

    public StatisticsService statisticsService() {
        return statisticsService;
    }

    public AuditService auditService() {
        return auditService;
    }

    public DatabaseManager databaseManager() {
        return databaseManager;
    }
}