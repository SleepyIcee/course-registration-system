package controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Scanner;
import model.*;

public class CourseRegistrationSystem {
    public static final int MAX_COURSES = 50;
    public static final int MAX_USERS = 50;

    private Course[] courses = new Course[MAX_COURSES];
    private User[] users = new User[MAX_USERS];
    private int numCourses;
    private int numUsers;
    private User currentUser;

    
    private static final String COURSE_FILE = "courses.txt";
    private static final String REGISTRATION_FILE = "registrations.txt";

    public CourseRegistrationSystem() {
        addUser(new Student("CA25110", "Student 1"));
        addUser(new Student("CA25111", "Student 2"));
        addUser(new Student("CA25112", "Student 3"));
        addUser(new StaffMember("S001", "Staff 1"));
        addUser(new StaffMember("S002", "Staff 2"));

        
        if (!loadCourses()) {
            addCourse(new Course("BCS2163", "OBJECT ORIENTED DESIGN & IMPLEMENTATION", 3));
            addCourse(new Course("BCN3173", "EMBEDDED SYSTEM APPLICATION AND DESIGN", 3));
            addCourse(new Course("BCN2173", "OPERATING SYSTEMS", 3));
            addCourse(new Course("BCN2203", "NETWORK TECHNOLOGIES", 3));
            addCourse(new Course("BCN2103", "NETWORK PROGRAMMING", 3));
            addCourse(new Course("BCS2203", "SOFTWARE ENGINEERING", 3));
            addCourse(new Course("BCN3203", "Internet Of Things", 3));
            addCourse(new Course("ULB3003", "GERMAN LANGUAGE", 2));
            addCourse(new Course("ULB2003", "ARABIC LANGUAGE", 2));
        }

        
        loadRegistrations();
        Runtime.getRuntime().addShutdownHook(new Thread(this::saveRegistrations));
    }

  
    private boolean loadCourses() {
        File file = new File(COURSE_FILE);
        if (!file.exists()) {
            return false;
        }
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine() && numCourses < MAX_COURSES) {
                String[] parts = reader.nextLine().trim().split("\\|");
                if (parts.length == 3) {
                    try {
                        courses[numCourses] = new Course(parts[0], parts[1], Integer.parseInt(parts[2]));
                        numCourses++;
                    } catch (NumberFormatException e) {
                        
                    }
                }
            }
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    
    private void saveCourses() {
        try (PrintWriter writer = new PrintWriter(COURSE_FILE)) {
            for (int i = 0; i < numCourses; i++) {
                writer.println(courses[i].getCourseId() + "|" + courses[i].getTitle() + "|" + courses[i].getCreditHours());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not save the courses to " + COURSE_FILE);
        }
    }

  
    private void saveRegistrations() {
        try (PrintWriter writer = new PrintWriter(REGISTRATION_FILE)) {
            for (int i = 0; i < numUsers; i++) {
                if (users[i] instanceof Student) {
                    Student student = (Student) users[i];
                    Course[] list = student.getRegisteredCourses();
                    for (int j = 0; j < student.getNumRegistered(); j++) {
                        writer.println(student.getUserId() + "," + list[j].getCourseId());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not save the registrations");
        }
    }

    private void loadRegistrations() {
        File file = new File(REGISTRATION_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] parts = reader.nextLine().split(",");
                if (parts.length != 2) {
                    continue;
                }
                User user = findUser(parts[0]);
                Course course = findCourse(parts[1]);
                if (user instanceof Student && course != null) {
                    ((Student) user).registerCourse(course);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not read the registrations");
        }
    }

    private static boolean isBlank(String s) {
        if (s == null) {
            return true;
        }
        if (s.trim().isEmpty()) {
            return true;
        }
        return false;
    }

    public boolean addUser(User user) {
        if (user == null) {
            return false;
        }
        if (isBlank(user.getUserId())) {
            return false;
        }
        if (numUsers >= MAX_USERS) {
            return false;
        }
        if (findUser(user.getUserId()) != null) {
            return false;
        }

        users[numUsers] = user;
        numUsers++;
        return true;
    }

    public User login(String userId) {
        User user = findUser(userId);
        if (user != null) {
            currentUser = user;
        }
        return user;
    }

    private User findUser(String userId) {
        if (isBlank(userId)) {
            return null;
        }

        String id = userId.trim();
        for (int i = 0; i < numUsers; i++) {
            if (users[i] != null && id.equalsIgnoreCase(users[i].getUserId())) {
                return users[i];
            }
        }
        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public int getNumCourses() {
        return numCourses;
    }

    public Course[] getAvailableCourses() {
        return Arrays.copyOf(courses, numCourses);
    }

    public void displayAvailableCourses() {
        if (numCourses == 0) {
            System.out.println("No courses available");
            return;
        }

        System.out.println("\n--- Available Courses ---");
        for (int i = 0; i < numCourses; i++) {
            System.out.print((i + 1) + ". ");
            courses[i].displayInfo();
        }
    }

    private int findCourseIndex(String courseId) {
        if (isBlank(courseId)) {
            return -1;
        }

        String id = courseId.trim();
        for (int i = 0; i < numCourses; i++) {
            if (courses[i] != null && id.equalsIgnoreCase(courses[i].getCourseId())) {
                return i;
            }
        }
        return -1;
    }

    public Course findCourse(String courseId) {
        int i = findCourseIndex(courseId);
        if (i >= 0) {
            return courses[i];
        }
        return null;
    }

    public boolean validateCourse(String courseId, String title, int creditHours) {
        if (isBlank(courseId) || isBlank(title) || creditHours <= 0) {
            return false;
        }

        return true;
    }

    public boolean addCourse(Course course) {
        if (course == null || numCourses >= MAX_COURSES ||
            !validateCourse(course.getCourseId(), course.getTitle(), course.getCreditHours()) ||
            findCourse(course.getCourseId()) != null) {
            return false;
        }

        course.setCourseId(course.getCourseId().trim().toUpperCase());
        course.setTitle(course.getTitle().trim());
        courses[numCourses] = course;
        numCourses++;

        saveCourses();
        return true;
    }

  
    public String registerCourse(String courseId) {
        if (!(currentUser instanceof Student)) {
            return "Only students can register";
        }
        Student student = (Student) currentUser;
        Course course = findCourse(courseId);
        if (course == null) {
            return "Course not found";
        }
        if (student.isAlreadyRegistered(course.getCourseId())) {
            return "Course already registered";
        }
        if (student.getTotalCreditHours() + course.getCreditHours() > Student.MAX_CREDIT) {
            return "Credit hour limit exceeded";
        }
        if (!student.registerCourse(course)) {
            return "Failed to register course.";
        }
        return "Successfully registered for " + course.getCourseId() + " - " + course.getTitle();
    }

    public boolean removeCourse(String courseId) {
        int idx = findCourseIndex(courseId);
        if (idx == -1) {
            return false;
        }

        String removedId = courses[idx].getCourseId();
        for (int i = idx; i < numCourses - 1; i++) {
            courses[i] = courses[i + 1];
        }
        courses[numCourses - 1] = null;
        numCourses--;

        for (int i = 0; i < numUsers; i++) {
            if (users[i] instanceof Student) {
                ((Student) users[i]).dropCourse(removedId);
            }
        }
        saveCourses();
        return true;
    }

    public boolean updateCourse(String courseId, String newTitle, int newCreditHours) {
        if (!validateCourse(courseId, newTitle, newCreditHours)) {
            return false;
        }

        Course existing = findCourse(courseId);
        if (existing == null) {
            return false;
        }

        existing.setTitle(newTitle.trim());
        existing.setCreditHours(newCreditHours);

        saveCourses();
        return true;
    }
}
