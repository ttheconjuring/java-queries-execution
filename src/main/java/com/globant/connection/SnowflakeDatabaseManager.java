package com.globant.connection;

/**
 * Manages connections to a Snowflake database.
 * Credentials are provided via the constructor.
 */
public class SnowflakeDatabaseManager extends AbstractDatabaseManager {
    public SnowflakeDatabaseManager(String url, String username, String password) {
        super(url, username, password);
    }
}