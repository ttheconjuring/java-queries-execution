package com.globant.procedure;

import com.globant.connection.DatabaseManager;
import com.globant.procedure.orcl.Direction;
import com.globant.procedure.orcl.Parameter;
import com.globant.utility.ResultSetPrinter;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An implementation of ProcedureExecutor for calling Oracle stored procedures.
 * It handles IN/OUT parameters and REF_CURSOR outputs.
 */
public class OracleProcedureExecutor implements ProcedureExecutor {

    // This field holds the manager (Oracle, Snowflake, etc.) that was passed in.
    private final DatabaseManager databaseManager;
    private final String name;
    private final List<Parameter> parameters;

    /**
     * Constructs a StoredProcedure with a given name and a pre-defined list of parameters.
     *
     * @param databaseManager The database manager needed for the connection with the database
     * @param name            The name of the stored procedure.
     */
    public OracleProcedureExecutor(DatabaseManager databaseManager, String name) {
        this.databaseManager = databaseManager;
        this.name = name;
        this.parameters = new ArrayList<>();
    }

    /**
     * Constructs a StoredProcedure with a given name and a pre-defined list of parameters.
     *
     * @param databaseManager The database manager needed for the connection with the database
     * @param name            The name of the stored procedure.
     * @param parameters      A list of {@link Parameter} objects representing the procedure's parameters.
     */
    public OracleProcedureExecutor(DatabaseManager databaseManager, String name, List<Parameter> parameters) {
        this.databaseManager = databaseManager;
        this.name = name;
        this.parameters = parameters;
    }

    /**
     * Executes the configured stored procedure.
     * <p>
     * This method uses a JDBC {@link java.sql.CallableStatement} to:
     * <ol>
     * <li>Set {@code IN} parameter values and register {@code OUT} parameter types.</li>
     * <li>Execute the stored procedure.</li>
     * <li>Retrieve and process results from any {@code OUT} parameters.</li>
     * </ol>
     * Database resources are managed via a try-with-resources statement. Any exceptions
     * are caught and their stack trace is printed to standard error.
     */
    @Override
    public void execute() {
        // Generate the JDBC-compliant call string, e.g., "{call MY_PROC(?,?)}".
        String procedureCallString = getProcedureCallString();

        // Use a try-with-resources block to ensure the connection and statement are automatically closed.
        try (Connection connection = this.databaseManager.getConnection();
             CallableStatement callableStatement = connection.prepareCall(procedureCallString)) {

            // 1. Register all parameters before execution (IN and OUT).
            int n = this.parameters.size();
            for (int i = 0; i < n; i++) {
                Parameter param = parameters.get(i);
                int paramIndex = i + 1; // JDBC parameter indexes are 1-based.
                if (param.getDirection() == Direction.IN) {
                    // For IN parameters, set their value in the statement.
                    callableStatement.setObject(paramIndex, param.getValue(), param.getType());
                } else {
                    // For OUT parameters, register their SQL type so JDBC knows what to expect.
                    callableStatement.registerOutParameter(paramIndex, param.getType());
                }
            }

            // 2. Execute the procedure call.
            callableStatement.execute();

            // 3. Retrieve and print any results from OUT parameters.
            printResult(callableStatement);

        } catch (Exception e) {
            System.err.println("Error calling procedure '" + this.name + "'.");
            e.printStackTrace();
        }
    }

    /**
     * Generates the SQL string required for a {@link CallableStatement}.
     * The format is "{call procedure_name(?,?,...)}", where the number of question marks
     * matches the number of parameters.
     *
     * @return A formatted string for the JDBC procedure call.
     */
    private String getProcedureCallString() {
        // Create a string of question marks separated by commas, e.g., "?, ?, ?".
        String questionMarks = String.join(", ", Collections.nCopies(this.parameters.size(), "?"));
        // Format the final JDBC call string.
        return String.format("{call %s(%s)}", name, questionMarks);
    }

    /**
     * Retrieves and prints the values of all registered OUT parameters from a completed {@link CallableStatement}.
     * It has special handling for REF_CURSOR types to print the entire result set.
     *
     * @param callableStatement The statement that has already been executed.
     * @throws SQLException if a database access error occurs.
     */
    public void printResult(CallableStatement callableStatement) throws SQLException {
        System.out.println("--- Procedure Output ---");
        for (int i = 0; i < parameters.size(); i++) {
            Parameter param = parameters.get(i);
            // Only process OUT parameters, as IN parameters have no return value.
            if (param.getDirection() == Direction.OUT) {
                int paramIndex = i + 1;
                // Special handling for Oracle's SYS_REFCURSOR, which returns a ResultSet.
                if (param.getType() == Types.REF_CURSOR) {
                    System.out.println("Output for CURSOR parameter " + param.getName() + ":");
                    // Retrieve the ResultSet from the OUT parameter...
                    try (ResultSet resultSet = (ResultSet) callableStatement.getObject(paramIndex)) {
                        // ...and print its contents in a formatted table.
                        ResultSetPrinter.print(resultSet);
                    }
                } else {
                    // Handle all others OUT parameters (e.g., VARCHAR, NUMBER).
                    String resultValue = callableStatement.getString(paramIndex);
                    System.out.println(param.getName() + ": " + resultValue);
                }
            }
        }
    }

}
