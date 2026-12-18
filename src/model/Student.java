package model;

public class Student extends User {
    private String studentId;

    public Student(String studentId) {
        super(studentId);
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
        setUserId(studentId);
    }
}
