package menus;

import auth.AuthService;
import services.AdminService;
import java.util.Scanner;

public class AdminMenu {
    private final Scanner sc = new Scanner(System.in);
    private final AdminService service = new AdminService();

    public void show(int userId) {
        while (true) {
            System.out.println("\n==== ADMIN MENU ====");
            System.out.println("1. Create Teacher");
            System.out.println("2. Create Student");
            System.out.println("3. Change My Password");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            String inp = sc.nextLine().trim();
            int ch = inp.isEmpty() ? -1 : Integer.parseInt(inp);

            switch (ch) {
                case 1 -> service.createTeacher();
                case 2 -> service.createStudent();
                case 3 -> {
                    System.out.print("New Password: ");
                    String np = sc.nextLine();
                    AuthService.changePassword(userId, np);
                }
                case 4 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }
}
