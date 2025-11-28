package com.globant.procedure;

import com.globant.connection.DatabaseManager;
import com.globant.utility.ResultSetPrinter;

import java.sql.*;
import java.util.Collections;
import java.util.List;

/**
 * An implementation of ProcedureExecutor for calling Snowflake stored procedures
 * that are expected to return a table of data.
 */
public class SnowflakeProcedureExecutor implements ProcedureExecutor {

    // This field holds the manager (Oracle, Snowflake, etc.) that was passed in.
    private final DatabaseManager databaseManager;
    private final String name;
    private final List<Object> arguments;

    /**
     * Constructs a StoredProcedure with a given name and a pre-defined list of parameters.
     *
     * @param databaseManager The database manager needed for the connection with the database
     * @param name            The name of the stored procedure.
     * @param arguments      A list of objects representing the procedure's parameters.
     */
    public SnowflakeProcedureExecutor(DatabaseManager databaseManager, String name, List<Object> arguments) {
        this.databaseManager = databaseManager;
        this.name = name;
        this.arguments = arguments;
    }

    /**
     * Executes a stored procedure specifically for a Snowflake database.
     * <p>
     * This implementation uses a two-step process tailored for Snowflake, which does not
     * use the standard JDBC {@link java.sql.CallableStatement} for returning results.
     * <ol>
     * <li><b>Execute Call:</b> A {@link java.sql.PreparedStatement} is used to run the
     * {@code CALL} command with its arguments.</li>
     * <li><b>Retrieve Results:</b> A second query is immediately executed to fetch the
     * procedure's output using Snowflake's {@code TABLE(RESULT_SCAN(LAST_QUERY_ID()))} function.
     * The resulting data is then printed.</li>
     * </ol>
     * Any {@link java.sql.SQLException} is caught, and an error is printed to standard error.
     */
    @Override
    public void execute() {
        // Snowflake uses a standard CALL statement, not a special CallableStatement
        String callString = getProcedureCallString();

        try (Connection connection = this.databaseManager.getConnection()) {

            // Step 1: Execute the CALL statement
            try (PreparedStatement ps = connection.prepareStatement(callString)) {
                for (int i = 0; i < arguments.size(); i++) {
                    // Set parameters accordingly.
                    ps.setObject(i + 1, arguments.get(i));
                }
                // Execute the procedure.
                ps.execute();
            }

            // Step 2: Query the result of the last command
            System.out.println("--- Procedure Output for " + this.name + " ---");
            try (Statement resultStatement = connection.createStatement();
                 ResultSet rs = resultStatement.executeQuery("SELECT * FROM TABLE(RESULT_SCAN(LAST_QUERY_ID()))")) {
                ResultSetPrinter.print(rs);
            }

        } catch (Exception e) {
            System.err.println("Error calling Snowflake procedure '" + this.name + "'.");
            e.printStackTrace();
        }
    }

    /**
     * Generates the SQL string required for a procedure call.
     * The format is "CALL procedure_name(?,?,...)", where the number of question marks
     * matches the number of parameters.
     *
     * @return A formatted string for the JDBC procedure call.
     */
    private String getProcedureCallString() {
        // Create a string of question marks separated by commas, e.g., "?, ?, ?".
        String questionMarks = String.join(", ", Collections.nCopies(this.arguments.size(), "?"));
        // Format the final JDBC call string.
        return String.format("CALL %s(%s)", this.name, questionMarks);
    }
}
