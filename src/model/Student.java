package model;

import java.util.Arrays;

public class Student extends User {
    public static final int MAX_CREDIT = 20;

    private Course[] registeredCourses = new Course[MAX_CREDIT];
    private int numRegistered;

    public Student(String userId, String name) {
        super(userId, name);
    }

    public Course[] getRegisteredCourses() {
        return Arrays.copyOf(registeredCourses, numRegistered);
    }

    public int getNumRegistered() {
        return numRegistered;
    }

    public int getTotalCreditHours() {
        int total = 0;
        for (int i = 0; i < numRegistered; i++) {
            total += registeredCourses[i].getCreditHours();
        }

        return total;
    }

    private int findIndex(String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            return -1;
        }

        String id = courseId.trim();
        for (int i = 0; i < numRegistered; i++) {
            if (id.equalsIgnoreCase(registeredCourses[i].getCourseId())) {
                return i;
            }
        }

        return -1;
    }

    public boolean isAlreadyRegistered(String courseId) {
        if (findIndex(courseId) >= 0) {
            return true;
        }

        return false;
    }

    public boolean registerCourse(Course course) {
        if (course == null) {
            return false;
        }
        if (isAlreadyRegistered(course.getCourseId())) {
            return false;
        }
        if (numRegistered >= registeredCourses.length) {
            return false;
        }
        if (getTotalCreditHours() + course.getCreditHours() > MAX_CREDIT) {
            return false;
        }

        registeredCourses[numRegistered] = course;
        numRegistered++;

        return true;
    }

    public boolean dropCourse(String courseId) {
        int idx = findIndex(courseId);
        if (idx == -1) {
            return false;
        }

        for (int i = idx; i < numRegistered - 1; i++) {
            registeredCourses[i] = registeredCourses[i + 1];
        }

        registeredCourses[numRegistered - 1] = null;
        numRegistered--;

        return true;
    }

    @Override
    public void showMenu() {
        System.out.println("\n--- Student Menu (ID: " + userId + ", Name: " + name + ") ---" + "\n1. View Available Courses\n2. Search Course\n3. Register Course" + "\n4. Drop Course\n5. View Registered Courses\n6. Log out");
    }

    @Override
    public void displayInfo() {
        System.out.println("Student ID: " + userId + " | Name: " + name + " | Registered Courses: " + numRegistered + " | Total Credits: " + getTotalCreditHours() + "/" + MAX_CREDIT);
    }
}
