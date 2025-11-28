package com.globant.connection;

/**
 * Manages connections to an Oracle database.
 * Credentials are provided via the constructor.
 */
public class OracleDatabaseManager extends AbstractDatabaseManager {
    public OracleDatabaseManager(String url, String username, String password) {
        super(url, username, password);
    }
}