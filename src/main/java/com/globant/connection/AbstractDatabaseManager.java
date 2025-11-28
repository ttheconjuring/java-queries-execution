package com.globant.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * An abstract base class for database managers.
 * It handles the common logic of establishing a database connection.
 * Subclasses are responsible for providing the specific connection credentials.
 */
public abstract class AbstractDatabaseManager implements DatabaseManager {

    private final String url;
    private final String username;
    private final String password;

    /**
     * Constructs the manager with the necessary database credentials.
     * @param url The JDBC connection URL.
     * @param username The database username.
     * @param password The database password.
     */
    protected AbstractDatabaseManager(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * Gets a connection to the database using the provided credentials.
     * This method is final to prevent subclasses from overriding the core logic.
     * The caller is responsible for closing the connection.
     *
     * @return A database Connection object.
     * @throws SQLException if a database access error occurs.
     */
    @Override
    public final Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

}
