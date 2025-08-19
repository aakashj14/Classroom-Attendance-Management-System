package models;

public class Student {
    private int studentId;
    private int userId;
    private String rollNo;
    private String name;

    public Student(int studentId, int userId, String rollNo, String name) {
        this.studentId = studentId;
        this.userId = userId;
        this.rollNo = rollNo;
        this.name = name;
    }
    public int getStudentId() { return studentId; }
    public int getUserId() { return userId; }
    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
}
