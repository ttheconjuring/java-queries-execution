package com.globant.query;

import com.globant.connection.DatabaseManager;
import com.globant.utility.ResultSetPrinter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a SQL query to be executed against a database using JDBC.
 * This class encapsulates a SQL statement and its parameters, handling both
 * data retrieval (SELECT) and data manipulation (INSERT, UPDATE, DELETE) queries.
 * It uses a {@link PreparedStatement} to prevent SQL injection and includes a
 * sophisticated method for printing query results in a well-formatted table.
 */
public class Query {

    // This field holds the manager (Oracle, Snowflake, etc.) that was passed in.
    private final DatabaseManager databaseManager;
    private String statement;
    private List<String> parameters;

    /**
     * Constructs a new Query with a required DatabaseManager and a SQL statement.
     *
     * @param databaseManager The database manager (created by your factory) to use for the connection.
     * @param statement The SQL query string, using '?' as placeholders for parameters.
     */
    public Query(DatabaseManager databaseManager, String statement) {
        this.databaseManager = databaseManager;
        this.statement = statement;
        this.parameters = new ArrayList<>();
    }

    /**
     * Constructs a new Query with a DatabaseManager, SQL statement, and a pre-defined list of parameters.
     *
     * @param databaseManager The database manager (created by your factory) to use for the connection.
     * @param statement  The SQL query string.
     * @param parameters A list of String values for the '?' placeholders in the statement.
     */
    public Query(DatabaseManager databaseManager, String statement, List<String> parameters) {
        this.databaseManager = databaseManager;
        this.statement = statement;
        this.parameters = parameters;
    }

    /**
     * Sets or updates the SQL statement for this query.
     *
     * @param statement The new SQL query string.
     */
    public void setStatement(String statement) {
        this.statement = statement;
    }

    /**
     * Sets or updates the list of parameters for this query.
     *
     * @param parameters The new list of String parameters.
     */
    public void setParameters(List<String> parameters) {
        this.parameters = parameters;
    }

    /**
     * Executes the query against the database.
     * This method automatically determines whether to run a SELECT query or an update
     * (INSERT, UPDATE, DELETE). It handles connection management, parameter binding,
     * and result processing or reporting.
     */
    public void execute() {
        // A "SELECT" query will return results, others will update data.
        // We use .trim() and .toUpperCase() for a more reliable check.
        boolean isSelectQuery = this.statement.trim().toUpperCase().startsWith("SELECT");

        // Use try-with-resources to ensure the connection and statement are auto-closed.
        try (Connection connection = this.databaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(statement)) {

            // Step 1: Bind parameters to the PreparedStatement BEFORE executing.
            int n = this.parameters.size();
            for (int i = 0; i < n; i++) {
                // Parameter index in JDBC is 1-based.
                preparedStatement.setString(i + 1, parameters.get(i));
            }

            // Step 2: Execute the query using the correct method.
            if (isSelectQuery) {
                // Use executeQuery for SELECT and process the results.
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ResultSetPrinter.print(resultSet);
                }
            } else {
                // Use executeUpdate for INSERT, UPDATE, DELETE.
                int rowsAffected = preparedStatement.executeUpdate();
                System.out.println("Query successful. " + rowsAffected + " row(s) affected.");
            }

        } catch (SQLException e) {
            System.err.println("Database error while executing the query :(");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred :(");
            e.printStackTrace();
        }
    }

}
