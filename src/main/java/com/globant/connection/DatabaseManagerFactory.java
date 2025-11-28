package com.globant.connection;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * A factory for creating DatabaseManager instances based on a configuration file.
 * This class abstracts away the specific implementation details of the database managers.
 */
public class DatabaseManagerFactory {

    private static final Properties properties = new Properties();

    // Load the properties from the config file once
    static {
        try (InputStream input = DatabaseManagerFactory.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                System.out.println("Sorry, unable to find database.properties");
            }
            properties.load(input);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Creates and returns a DatabaseManager based on the 'db.type' property.
     * @return An initialized DatabaseManager.
     * @throws IllegalArgumentException if the db.type is invalid or not set.
     */
    public static DatabaseManager getManager() {
        String dbType = properties.getProperty("db.type");

        if (dbType == null) {
            throw new IllegalArgumentException("Database type 'db.type' not specified in database.properties");
        }

        switch (dbType.toLowerCase()) {
            case "oracle":
                return new OracleDatabaseManager(
                        properties.getProperty("oracle.db.url"),
                        properties.getProperty("oracle.db.username"),
                        properties.getProperty("oracle.db.password")
                );
            case "snowflake":
                return new SnowflakeDatabaseManager(
                        properties.getProperty("snowflake.db.url"),
                        properties.getProperty("snowflake.db.username"),
                        properties.getProperty("snowflake.db.password")
                );
            default:
                throw new IllegalArgumentException("Invalid database type specified: " + dbType);
        }
    }
}