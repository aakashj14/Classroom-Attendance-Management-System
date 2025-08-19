package models;

public class Teacher {
    private int teacherId;
    private int userId;
    private String name;
    private String subject;

    public Teacher(int teacherId, int userId, String name, String subject) {
        this.teacherId = teacherId;
        this.userId = userId;
        this.name = name;
        this.subject = subject;
    }
    public int getTeacherId() { return teacherId; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getSubject() { return subject; }
}
