package com.globant;

import com.globant.connection.DatabaseManager;
import com.globant.connection.DatabaseManagerFactory;
import com.globant.connection.OracleDatabaseManager;
import com.globant.connection.SnowflakeDatabaseManager;
import com.globant.procedure.orcl.Direction;
import com.globant.procedure.orcl.Parameter;
import com.globant.procedure.OracleProcedureExecutor;
import com.globant.procedure.ProcedureExecutor;
import com.globant.procedure.SnowflakeProcedureExecutor;

import java.sql.Types;
import java.util.Arrays;
import java.util.List;

public class ProcedureMain {
    public static void main(String[] args) {
        try {
            // 1. Get the configured database manager from the factory.
            // The factory reads database.properties to decide which one to create.
            DatabaseManager databaseManager = DatabaseManagerFactory.getManager();
            System.out.println("Factory created a manager for: " + databaseManager.getClass().getSimpleName().replace("DatabaseManager", ""));

            ProcedureExecutor procedureExecutor;

            if (databaseManager instanceof OracleDatabaseManager) {
                // Procedure
                String name = "slp_bill_bbd_sp";

                // Parameters
                List<Parameter> parameters = Arrays.asList(
                        new Parameter(Direction.IN, "in_c_bill_curr", "USD", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_bill_mo", "2025-04", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_i_brrw_inst_mnem", "BR01", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_c_grp_type", "GT", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_iss_typ_grp_mnem_desc", "DESC", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_f_cltrl_type", "F", Types.VARCHAR),
                        new Parameter(Direction.IN, "in_sortparam", null, Types.VARCHAR),
                        new Parameter(Direction.OUT, "po_ref_cur", null, Types.REF_CURSOR)
                );

                procedureExecutor = new OracleProcedureExecutor(databaseManager, name, parameters);
            } else if (databaseManager instanceof SnowflakeDatabaseManager) {
                // Procedure
                String name = "sp_rls_one_acct";

                // Parameters (do not use the Parameter class)
                List<Object> parameters = Arrays.asList("USERA99999", "2", 42);

                procedureExecutor = new SnowflakeProcedureExecutor(databaseManager, name, parameters);
            } else {
                throw new UnsupportedOperationException("No procedure executor for this database type.");
            }

            // Call the procedure.
            procedureExecutor.execute();

        } catch (Exception e) {
            System.err.println("An error occurred in the application!");
            e.printStackTrace();
        }
    }
}
