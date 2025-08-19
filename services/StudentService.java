package services;

import db.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class StudentService {
    private final Scanner sc = new Scanner(System.in);
    private int studentId;

    public StudentService(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT student_id FROM students WHERE user_id=?"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                studentId = rs.getInt(1);
            } else {
                System.out.println("Student not found for this user.");
            }
        } catch (Exception e) {
            System.out.println("Student load error: " + e.getMessage());
        }
    }

    public void markAttendance() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Paste QR text (sessionId|token): ");
            String qrText = sc.nextLine().trim();
            String[] parts = qrText.split("\\|");
            if (parts.length != 2) {
                System.out.println("Invalid QR text format.");
                return;
            }

            String sessionId = parts[0];
            String token = parts[1];

            // Validate session & token & expiry
            PreparedStatement ps = conn.prepareStatement(
                "SELECT session_id FROM sessions " +
                "WHERE session_id=? AND token=? AND expiry_time > NOW()"
            );
            ps.setString(1, sessionId);
            ps.setString(2, token);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Invalid or expired QR code.");
                return;
            }

            // Insert attendance with both session_id and qr_text
            try {
                ps = conn.prepareStatement(
                    "INSERT INTO attendance(session_id, student_id, qr_text, marked_at) VALUES(?,?,?,NOW())"
                );
                ps.setString(1, sessionId); // correct session ID
                ps.setInt(2, studentId);
                ps.setString(3, qrText); // full QR text
                ps.executeUpdate();
                System.out.println("Attendance marked successfully!");
            } catch (SQLIntegrityConstraintViolationException dup) {
                System.out.println("Already marked attendance for this session.");
            }

        } catch (Exception e) {
            System.out.println("Mark attendance error: " + e.getMessage());
        }
    }


    public void viewMyAttendance() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT ses.session_id, ses.subject, ses.date_time " +
                "FROM attendance a " +
                "JOIN sessions ses ON a.session_id = ses.session_id " +
                "WHERE a.student_id=? " +
                "ORDER BY ses.date_time DESC"
            );
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- My Attendance ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println("Session " + rs.getString("session_id") +
                        " | " + rs.getString("subject") +
                        " | " + rs.getTimestamp("date_time"));
            }
            if (!any) {
                System.out.println("(no attendance yet)");
            }
        } catch (Exception e) {
            System.out.println("View my attendance error: " + e.getMessage());
        }
    }
}
