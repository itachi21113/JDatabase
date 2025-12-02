
package org.programming.utkarsh;
import java.nio.ByteBuffer;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String dbFile = "my-test.db";
        Table table = new Table(dbFile);

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to J-DB.");
        System.out.println("Type 'exit' to quit.");
        System.out.println("Commands: insert <id> <name> <email> | select");

        while (true) {
            // 1. PRINT PROMPT
            System.out.print("db > ");

            // 2. READ INPUT
            String inputLine = scanner.nextLine().trim();

            // 3. META COMMANDS (Non-SQL)
            if (inputLine.equals("exit")) {
                table.close();
                System.out.println("Bye!");
                break;
            }

            // 4. PARSE & EXECUTE SQL
            processCommand(inputLine, table);
        }
    }

    private static void processCommand(String input, Table table) {
        if (input.startsWith("insert")) {
            executeInsert(input, table);
        } else if (input.startsWith("select")) {
            executeSelect(table);
        } else {
            System.out.println("Unrecognized command: " + input);
        }
    }

    private static void executeInsert(String input, Table table) {
        // Basic Parsing: Split string by spaces
        // input format: "insert 1 user1 person@email.com"
        String[] parts = input.split(" ");

        if (parts.length != 4) {
            System.out.println("Error: Syntax is 'insert <id> <username> <email>'");
            return;
        }

        try {
            int id = Integer.parseInt(parts[1]);
            String username = parts[2];
            String email = parts[3];

            // Validation (Database constraints)
            if (id < 0) {
                System.out.println("Error: ID must be positive.");
                return;
            }
            if (username.length() > 32) {
                System.out.println("Error: Username too long (max 32).");
                return;
            }
            if (email.length() > 255) {
                System.out.println("Error: Email too long (max 255).");
                return;
            }

            Row newRow = new Row(id, username, email);
            table.insert(newRow);
            System.out.println("Executed.");

        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be a number.");
        }
    }

    private static void executeSelect(Table table) {
        // Scan the whole table
        long startTime = System.currentTimeMillis();
        int count = 0;

        for (int i = 0; i < table.getRowCount(); i++) {
            Row row = table.select(i);
            System.out.println(row);
            count++;
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Found " + count + " rows (" + (endTime - startTime) + "ms)");
    }
}