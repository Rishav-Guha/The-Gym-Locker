package com.gymlocker.app;

import com.gymlocker.dao.GymLockerDao;
import com.gymlocker.model.LockerStatus;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final GymLockerDao DAO = new GymLockerDao();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readInt();

            switch (choice) {
                case 1:
                    addMember();
                    break;
                case 2:
                    assignLocker();
                    break;
                case 3:
                    releaseLocker();
                    break;
                case 4:
                    viewLockerStatus();
                    break;
                case 5:
                    System.out.println("Goodbye!");
                    SC.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n==== Gym Locker System ====");
        System.out.println("1. Add Member");
        System.out.println("2. Assign Locker");
        System.out.println("3. Release Locker");
        System.out.println("4. View Locker Status");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    private static int readInt() {
        while (!SC.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            SC.next();
        }
        int value = SC.nextInt();
        SC.nextLine();
        return value;
    }

    private static Date readDate(String label) {
        while (true) {
            try {
                System.out.print(label + " (YYYY-MM-DD): ");
                String value = SC.nextLine().trim();
                return Date.valueOf(LocalDate.parse(value));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format.");
            }
        }
    }

    private static void addMember() {
        try {
            System.out.print("Enter Name: ");
            String name = SC.nextLine();

            System.out.print("Enter Phone: ");
            String phone = SC.nextLine();

            System.out.print("Enter Plan (monthly/quarterly/annual): ");
            String plan = SC.nextLine();

            DAO.addMember(name, phone, plan);
            System.out.println("Member added successfully.");
        } catch (SQLException e) {
            System.out.println("Failed to add member: " + e.getMessage());
        }
    }

    private static void assignLocker() {
        try {
            System.out.print("Enter Member ID: ");
            int memberId = readInt();
            Date assignedOn = readDate("Enter Assigned Date");

            DAO.assignLocker(memberId, assignedOn);
            System.out.println("Locker assigned successfully.");
        } catch (SQLException e) {
            System.out.println("Failed to assign locker: " + e.getMessage());
        }
    }

    private static void releaseLocker() {
        try {
            System.out.print("Enter Locker Number (e.g., Locker 01): ");
            String lockerNo = SC.nextLine();
            Date releasedOn = readDate("Enter Released Date");

            DAO.releaseLocker(lockerNo, releasedOn);
            System.out.println("Locker released successfully.");
        } catch (SQLException e) {
            System.out.println("Failed to release locker: " + e.getMessage());
        }
    }

    private static void viewLockerStatus() {
        try {
            List<LockerStatus> statuses = DAO.viewLockerStatus();
            System.out.println("\n===== Locker Status =====");

            for (LockerStatus row : statuses) {
                if (row.getMemberId() == null) {
                    System.out.printf("%s | Status: %s | [FREE]%n", row.getLockerNo(), row.getStatus());
                } else {
                    System.out.printf(
                        "%s | Member ID: %d | Name: %s | Phone: %s | Plan: %s | Status: %s | Assigned: %s%n",
                        row.getLockerNo(),
                        row.getMemberId(),
                        row.getMemberName(),
                        row.getPhone(),
                        row.getPlan(),
                        row.getStatus(),
                        row.getAssignedOn()
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to view locker status: " + e.getMessage());
        }
    }
}
