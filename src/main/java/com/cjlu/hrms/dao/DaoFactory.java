package com.cjlu.hrms.dao;

import com.cjlu.hrms.dao.derby.DerbyAuditDao;
import com.cjlu.hrms.dao.derby.DerbyDepartmentDao;
import com.cjlu.hrms.dao.derby.DerbyEmployeeDao;
import com.cjlu.hrms.dao.derby.DerbyUserDao;

import javax.sql.DataSource;

/**
 * Factory that builds the Derby DAO family from one {@link DataSource}.
 *
 * <p>The rest of the application depends on the DAO interfaces only, so switching the storage
 * engine would mean changing this class and nothing else.</p>
 */
public final class DaoFactory {

    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;
    private final UserDao userDao;
    private final AuditDao auditDao;

    private DaoFactory(DataSource dataSource) {
        this.departmentDao = new DerbyDepartmentDao(dataSource);
        this.employeeDao = new DerbyEmployeeDao(dataSource);
        this.userDao = new DerbyUserDao(dataSource);
        this.auditDao = new DerbyAuditDao(dataSource);
    }

    public static DaoFactory create(DataSource dataSource) {
        return new DaoFactory(dataSource);
    }

    public DepartmentDao departments() {
        return departmentDao;
    }

    public EmployeeDao employees() {
        return employeeDao;
    }

    public UserDao users() {
        return userDao;
    }

    public AuditDao audit() {
        return auditDao;
    }
}