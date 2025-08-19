package menus;

import auth.AuthService;
import services.StudentService;
import java.util.Scanner;

public class StudentMenu {
    private final Scanner sc = new Scanner(System.in);
    private final StudentService service;
    private final int userId;

    public StudentMenu(int userId) {
        this.userId = userId;
        this.service = new StudentService(userId);
    }

    public void show(int userId) {
        while (true) {
            System.out.println("\n==== STUDENT MENU ====");
            System.out.println("1. Mark Attendance");
            System.out.println("2. View My Attendance");
            System.out.println("3. Change Password");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            String inp = sc.nextLine().trim();
            int ch = inp.isEmpty() ? -1 : Integer.parseInt(inp);

            switch (ch) {
                case 1 -> service.markAttendance();
                case 2 -> service.viewMyAttendance();
                case 3 -> {
                    System.out.print("New Password: ");
                    String np = sc.nextLine();
                    AuthService.changePassword(this.userId, np);
                }
                case 4 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }
}
