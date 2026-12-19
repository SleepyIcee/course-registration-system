package model;

public class Course implements Displayable {
    private String courseId;
    private String title;
    private int creditHours;

    public Course(String courseId, String title, int creditHours) {
        this.courseId = courseId;
        this.title = title;
        this.creditHours = creditHours;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    @Override
    public void displayInfo() {
        System.out.println(courseId + " - " + title + " (" + creditHours + " credits)");
    }
}
