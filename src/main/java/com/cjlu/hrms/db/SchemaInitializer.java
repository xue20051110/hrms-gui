package com.cjlu.hrms.db;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the Derby schema on first start. Running this against an existing database is a no-op,
 * which is what makes the application "no manual configuration".
 */
public final class SchemaInitializer {

    private static final String[] TABLES = {"DEPARTMENT", "EMPLOYEE", "APP_USER", "AUDIT_LOG"};

    private SchemaInitializer() {
    }

    public static void initialize(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                if (!exists(connection, "DEPARTMENT")) {
                    statement.executeUpdate("""
                            CREATE TABLE department (
                                id          VARCHAR(8)   NOT NULL PRIMARY KEY,
                                name        VARCHAR(40)  NOT NULL,
                                location    VARCHAR(60),
                                description VARCHAR(200)
                            )""");
                }
                if (!exists(connection, "EMPLOYEE")) {
                    statement.executeUpdate("""
                            CREATE TABLE employee (
                                id            VARCHAR(8)    NOT NULL PRIMARY KEY,
                                employee_no   VARCHAR(12)   NOT NULL,
                                name          VARCHAR(40)   NOT NULL,
                                email         VARCHAR(80)   NOT NULL,
                                phone         VARCHAR(20),
                                department_id VARCHAR(8)    NOT NULL,
                                position      VARCHAR(40)   NOT NULL,
                                salary        DECIMAL(12,2) NOT NULL,
                                hire_date     DATE          NOT NULL,
                                employee_type VARCHAR(12)   NOT NULL,
                                bonus         DECIMAL(12,2) NOT NULL DEFAULT 0,
                                CONSTRAINT fk_employee_department
                                    FOREIGN KEY (department_id) REFERENCES department (id)
                            )""");
                }
                if (!exists(connection, "APP_USER")) {
                    statement.executeUpdate("""
                            CREATE TABLE app_user (
                                username      VARCHAR(20) NOT NULL PRIMARY KEY,
                                display_name  VARCHAR(40) NOT NULL,
                                role          VARCHAR(20) NOT NULL,
                                salt          VARCHAR(32) NOT NULL,
                                password_hash VARCHAR(64) NOT NULL
                            )""");
                }
                if (!exists(connection, "AUDIT_LOG")) {
                    statement.executeUpdate("""
                            CREATE TABLE audit_log (
                                id          INTEGER      NOT NULL GENERATED ALWAYS AS IDENTITY
                                                         (START WITH 1, INCREMENT BY 1),
                                happened_at TIMESTAMP    NOT NULL,
                                actor       VARCHAR(20)  NOT NULL,
                                action      VARCHAR(20)  NOT NULL,
                                entity      VARCHAR(20)  NOT NULL,
                                entity_id   VARCHAR(12),
                                detail      VARCHAR(200),
                                PRIMARY KEY (id)
                            )""");
                }
            }
        }
    }

    private static boolean exists(Connection connection, String table) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet tables = metaData.getTables(null, "APP", table, new String[]{"TABLE"})) {
            if (tables.next()) {
                return true;
            }
        }
        try (ResultSet tables = metaData.getTables(null, null, table, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    public static String[] tableNames() {
        return TABLES.clone();
    }
}