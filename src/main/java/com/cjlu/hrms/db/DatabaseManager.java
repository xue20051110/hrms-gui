package com.cjlu.hrms.db;

import com.cjlu.hrms.config.AppConfig;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton that owns the one embedded Derby data source used by the application.
 *
 * <p>Derby runs inside the same JVM as the Swing client, so there is no server to start and no
 * manual database setup: the first connection creates the database files under {@code db/}.</p>
 */
public final class DatabaseManager {

    private static volatile DatabaseManager instance;

    private final String databaseName;
    private final DriverManagerDataSource dataSource;

    private DatabaseManager(String databaseName) {
        this.databaseName = databaseName;
        this.dataSource = new DriverManagerDataSource(
                "jdbc:derby:" + databaseName + ";create=true");
    }

    public static DatabaseManager getInstance() {
        return getInstance(AppConfig.databaseName());
    }

    /**
     * Returns the singleton. The database name is a parameter only so the automated tests can point
     * the same class at an in-memory database; the application always calls the no-argument version.
     */
    public static DatabaseManager getInstance(String databaseName) {
        DatabaseManager local = instance;
        if (local == null || !local.databaseName.equals(databaseName)) {
            synchronized (DatabaseManager.class) {
                if (instance == null || !instance.databaseName.equals(databaseName)) {
                    instance = new DatabaseManager(databaseName);
                }
                local = instance;
            }
        }
        return local;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public Connection openConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public String getDatabaseName() {
        return databaseName;
    }

    /** Closes the embedded database cleanly. Derby always reports the shutdown as an error, hence the catch. */
    public void shutdown() {
        try {
            DriverManager.getConnection("jdbc:derby:" + databaseName + ";shutdown=true");
        } catch (SQLException expected) {
            // XJ004 / 08006 is Derby's normal "database shut down" signal.
        } finally {
            synchronized (DatabaseManager.class) {
                if (instance == this) {
                    instance = null;
                }
            }
        }
    }
}