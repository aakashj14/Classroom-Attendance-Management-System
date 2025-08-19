package services;

import db.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class AdminService {
    private final Scanner sc = new Scanner(System.in);

    public void createTeacher() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Username: ");  String username = sc.nextLine();
            System.out.print("Password: ");  String password = sc.nextLine();
            System.out.print("Teacher name: "); String name = sc.nextLine();
            System.out.print("Subject: "); String subject = sc.nextLine();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username,password,role) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, "TEACHER");
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO teachers(user_id, name, subject) VALUES(?,?,?)");
                ps2.setInt(1, userId);
                ps2.setString(2, name);
                ps2.setString(3, subject);
                ps2.executeUpdate();
                System.out.println("Teacher created!");
            }
        } catch (Exception e) {
            System.out.println("Create teacher error: " + e.getMessage());
        }
    }

    public void createStudent() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Username: ");  String username = sc.nextLine();
            System.out.print("Password: ");  String password = sc.nextLine();
            System.out.print("Student name: "); String name = sc.nextLine();
            System.out.print("Roll No: "); String rollNo = sc.nextLine();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username,password,role) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, "STUDENT");
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO students(user_id, name, roll_no) VALUES(?,?,?)");
                ps2.setInt(1, userId);
                ps2.setString(2, name);
                ps2.setString(3, rollNo);
                ps2.executeUpdate();
                System.out.println("Student created!");
            }
        } catch (Exception e) {
            System.out.println("Create student error: " + e.getMessage());
        }
    }
}
