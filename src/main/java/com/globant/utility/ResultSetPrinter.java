package com.globant.utility;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * A utility class for printing a ResultSet to the console in a well-formatted table.
 * The column widths are calculated dynamically based on the data.
 */
public class ResultSetPrinter {

    // Create a private constructor to prevent instantiation
    private  ResultSetPrinter() {}

    /**
     * Prints a {@link ResultSet} in a dynamically sized, formatted table.
     * This method performs two passes: first, it reads all data to calculate the
     * optimal width for each column, and second, it prints the formatted output.
     *
     * @param resultSet The result set to be printed.
     * @throws SQLException If a database access error occurs.
     */
    public static void print(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        // --- PASS 1: Calculate column widths by analyzing all headers and data ---
        List<String> headers = new ArrayList<>();
        List<Integer> columnWidths = new ArrayList<>();
        for (int i = 1; i <= columnCount; i++) {
            String header = metaData.getColumnName(i);
            headers.add(header);
            columnWidths.add(header.length());
        }

        List<List<String>> rows = new ArrayList<>();
        while (resultSet.next()) {
            List<String> newRow = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                String value = resultSet.getString(i) != null ? resultSet.getString(i) : "NULL";
                newRow.add(value);
                // Adjust column width if this cell's data is wider than the current max.
                if (value.length() > columnWidths.get(i - 1)) {
                    columnWidths.set(i - 1, value.length());
                }
            }
            rows.add(newRow);
        }

        if (rows.isEmpty()) {
            System.out.println("(No results found)");
            return;
        }

        // --- PASS 2: Print the fully formatted table using calculated widths ---
        printSeparator(columnWidths);
        printRow(headers, columnWidths);
        printSeparator(columnWidths);

        for (List<String> row : rows) {
            printRow(row, columnWidths);
        }
        printSeparator(columnWidths);
    }

    /**
     * Prints a separator line for the table, like: +---------+------------+
     *
     * @param widths A list of calculated widths for each column.
     */
    private static void printSeparator(List<Integer> widths) {
        System.out.print("+");
        for (Integer width : widths) {
            for (int i = 0; i < width + 2; i++) {
                System.out.print("-");
            }
            System.out.print("+");
        }
        System.out.println();
    }

    /**
     * Prints a single row of data, formatted to align with column widths.
     * Example: | Header1 | Another Header |
     *
     * @param row    A list of strings representing the data cells in the row.
     * @param widths A list of calculated widths for each column to ensure proper alignment.
     */
    private static void printRow(List<String> row, List<Integer> widths) {
        System.out.print("|");
        for (int i = 0; i < row.size(); i++) {
            String cell = row.get(i);
            int width = widths.get(i);
            System.out.printf(" %-" + width + "s |", cell);
        }
        System.out.println();
    }

}
