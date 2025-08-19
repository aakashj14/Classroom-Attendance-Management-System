package org;

import auth.AuthService;
import menus.AdminMenu;
import menus.TeacherMenu;
import menus.StudentMenu;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== QR Attendance (Console, Java + MySQL) ===");
        while (true) {
            System.out.println("\n==== LOGIN ====");
            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            System.out.print("Password: ");
            String password = sc.nextLine().trim();

            int userId = AuthService.login(username, password);
            if (userId == -1) continue;

            String role = AuthService.getRole(userId);
            if (role == null) {
                System.out.println("Role not found for this user.");
                continue;
            }

            switch (role) {
                case "Admin" -> new AdminMenu().show(userId);
                case "teacher" -> new TeacherMenu(userId).show(userId);
                case "student" -> new StudentMenu(userId).show(userId);
                default -> System.out.println("Unknown role: " + role);
            }
        }
    }
}
