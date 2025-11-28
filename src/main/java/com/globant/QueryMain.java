package com.globant;

import com.globant.connection.DatabaseManager;
import com.globant.connection.DatabaseManagerFactory;
import com.globant.query.Query;

import java.util.Arrays;
import java.util.List;

public class QueryMain {
    public static void main(String[] args) {
        try {
            // 1. Get the configured database manager from the factory.
            // The factory reads database.properties to decide which one to create.
            DatabaseManager databaseManager = DatabaseManagerFactory.getManager();
            System.out.println("Factory created a manager for: " + databaseManager.getClass().getSimpleName().replace("DatabaseManager", ""));

            // 2. Create a list of statements (optional).
            List<String> statements = Arrays.asList(
                    "TRUNCATE TABLE ac",
                    "TRUNCATE TABLE cust",
                    "INSERT INTO cust (i_cust_id, i_gsl_spnsr) VALUES ('1', 'USERA')",
                    "INSERT INTO ac (acct_id, i_cust_id)VALUES ('2', '1')"
            );

            // 3. Create a query instance and set initial statement.
            Query query = new Query(databaseManager, "SELECT 1 FROM DUAL");

            // 4. Execute queries
            for (String statement : statements) {
                query.setStatement(statement);
                query.execute();
            }

        } catch (Exception e) {
            System.err.println("An error occurred in the application!");
            e.printStackTrace();
        }
    }
}