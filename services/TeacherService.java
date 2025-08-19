package services;

import db.DBConnection;
import qr.QRCodeGenerator;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Scanner;

public class TeacherService {
    private final Scanner sc = new Scanner(System.in);
    private int teacherId;

    public TeacherService(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT teacher_id FROM teachers WHERE user_id=?"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                teacherId = rs.getInt(1);
            } else {
                System.out.println("Teacher not found for this user.");
            }
        } catch (Exception e) {
            System.out.println("Teacher load error: " + e.getMessage());
        }
    }

    public void createSession() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Subject: ");
            String subject = sc.nextLine();

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiry = now.plusMinutes(10); // 10 min validity
            String token = "TK" + System.currentTimeMillis();

            // session_id as teacherId_timestamp
            String sessionId = teacherId + "_" + System.currentTimeMillis();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO sessions(session_id, teacher_id, subject, date_time, expiry_time, token) VALUES(?,?,?,?,?,?)"
            );
            ps.setString(1, sessionId);
            ps.setInt(2, teacherId);
            ps.setString(3, subject);
            ps.setTimestamp(4, Timestamp.valueOf(now));
            ps.setTimestamp(5, Timestamp.valueOf(expiry));
            ps.setString(6, token);
            ps.executeUpdate();

            String qrData = sessionId + "|" + token;
            String file = "session_" + sessionId + ".png";
            QRCodeGenerator.generateQRCode(qrData, file);
            System.out.println("Session created! QR saved as " + file);
            System.out.println("QR Text (for console paste): " + qrData);

        } catch (Exception e) {
            System.out.println("Create session error: " + e.getMessage());
        }
    }

    public void viewPresentStudents() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter session ID (or full QR text): ");
            String input = sc.nextLine().trim();

            // Extract just the session ID part if a token is present
            String sessionId = input.contains("|") ? input.split("\\|")[0] : input;

            PreparedStatement ps = conn.prepareStatement(
                "SELECT s.roll_no, s.name " +
                "FROM attendance a " +
                "JOIN students s ON a.student_id = s.student_id " +
                "WHERE a.session_id = ? " +
                "ORDER BY s.roll_no"
            );
            ps.setString(1, sessionId);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Present Students ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println(rs.getString("roll_no") + " - " + rs.getString("name"));
            }
            if (!any) {
                System.out.println("(No students marked present for this session)");
            }
        } catch (Exception e) {
            System.out.println("View present error: " + e.getMessage());
        }
    }



    public void viewAbsentStudents() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter session ID (or full QR text): ");
            String input = sc.nextLine().trim();

            // Extract session ID if full QR text is pasted
            String sessionId = input.contains("|") ? input.split("\\|")[0] : input;

            // --- Present Students ---
            PreparedStatement psPresent = conn.prepareStatement(
                "SELECT s.roll_no, s.name " +
                "FROM attendance a " +
                "JOIN students s ON a.student_id = s.student_id " +
                "WHERE a.session_id = ? " +
                "ORDER BY s.roll_no"
            );
            psPresent.setString(1, sessionId);
            ResultSet rsPresent = psPresent.executeQuery();

            System.out.println("\n--- Present Students ---");
            boolean anyPresent = false;
            while (rsPresent.next()) {
                anyPresent = true;
                System.out.println(rsPresent.getString("roll_no") + " - " + rsPresent.getString("name"));
            }
            if (!anyPresent) System.out.println("(No students marked present)");

            // --- Absent Students ---
            PreparedStatement psAbsent = conn.prepareStatement(
                "SELECT s.roll_no, s.name " +
                "FROM students s " +
                "WHERE s.student_id NOT IN (SELECT student_id FROM attendance WHERE session_id = ?) " +
                "ORDER BY s.roll_no"
            );
            psAbsent.setString(1, sessionId);
            ResultSet rsAbsent = psAbsent.executeQuery();

            System.out.println("\n--- Absent Students ---");
            boolean anyAbsent = false;
            while (rsAbsent.next()) {
                anyAbsent = true;
                System.out.println(rsAbsent.getString("roll_no") + " - " + rsAbsent.getString("name"));
            }
            if (!anyAbsent) System.out.println("(No students absent / no students created)");
        } catch (Exception e) {
            System.out.println("View absent error: " + e.getMessage());
        }
    }


    public void viewStudentHistory() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter student roll number: ");
            String rollNo = sc.nextLine();

            PreparedStatement ps = conn.prepareStatement(
                "SELECT ses.session_id, ses.subject, ses.date_time " +
                "FROM attendance a " +
                "JOIN sessions ses ON a.session_id = ses.session_id " +
                "JOIN students st ON a.student_id = st.student_id " +
                "WHERE st.roll_no=? " +
                "ORDER BY ses.date_time DESC"
            );
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Attendance History (" + rollNo + ") ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println("Session " + rs.getString("session_id") +
                        " | " + rs.getString("subject") +
                        " | " + rs.getTimestamp("date_time"));
            }
            if (!any) System.out.println("(no records)");
        } catch (Exception e) {
            System.out.println("View history error: " + e.getMessage());
        }
    }
}
