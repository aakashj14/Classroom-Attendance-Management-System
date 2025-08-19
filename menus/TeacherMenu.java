package menus;

import auth.AuthService;
import services.TeacherService;
import java.util.Scanner;

public class TeacherMenu {
    private final Scanner sc = new Scanner(System.in);
    private final TeacherService service;
    private final int userId;

    public TeacherMenu(int userId) {
        this.userId = userId;
        this.service = new TeacherService(userId);
    }

    public void show(int userId) {
        while (true) {
            System.out.println("\n==== TEACHER MENU ====");
            System.out.println("1. Create Session & Generate QR");
            System.out.println("2. View Present Students");
            System.out.println("3. View Absent Students");
            System.out.println("4. View Student Attendance History");
            System.out.println("5. Change Password");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            String inp = sc.nextLine().trim();
            int ch = inp.isEmpty() ? -1 : Integer.parseInt(inp);

            switch (ch) {
                case 1 -> service.createSession();
                case 2 -> service.viewPresentStudents();
                case 3 -> service.viewAbsentStudents();
                case 4 -> service.viewStudentHistory();
                case 5 -> {
                    System.out.print("New Password: ");
                    String np = sc.nextLine();
                    AuthService.changePassword(this.userId, np);
                }
                case 6 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }
}
