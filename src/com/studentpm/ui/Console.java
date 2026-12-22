package com.studentpm.ui;

import com.studentpm.model.TaskPriority;
import com.studentpm.model.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Console input helpers shared by menu actions. */
public class Console {

    private final Scanner input;

    public Console(Scanner input) {
        this.input = input;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("Please enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    public TaskPriority readPriority(String prompt) {
        while (true) {
            String value = readLine(prompt + " (HIGH/MEDIUM/LOW): ").toUpperCase();
            try {
                return TaskPriority.valueOf(value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid priority. Choose HIGH, MEDIUM, or LOW.");
            }
        }
    }

    public TaskStatus readStatus(String prompt) {
        while (true) {
            String value = readLine(prompt + " (NOT_STARTED/IN_PROGRESS/COMPLETED): ").toUpperCase();
            try {
                return TaskStatus.valueOf(value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status. Choose NOT_STARTED, IN_PROGRESS, or COMPLETED.");
            }
        }
    }
}
