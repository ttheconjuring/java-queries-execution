package com.globant.procedure;

/**
 * Defines a common interface for executing a database procedure-like operation.
 * Concrete implementations will handle the specific logic for different database systems.
 */
public interface ProcedureExecutor {

    /**
     * Executes the procedure and prints its results.
     */
    void execute();
}
