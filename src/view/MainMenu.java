package view;

import java.util.Scanner;

import controller.CourseRegistrationSystem;
import model.Course;
import model.StaffMember;
import model.Student;
import model.User;

public class MainMenu {
    private Scanner scanner;
    private CourseRegistrationSystem system;

    public MainMenu() {
        this.scanner = new Scanner(System.in);
        this.system = new CourseRegistrationSystem();
    }

    public void run() {
        System.out.println("\n============================================================================");
        System.out.println(" UMPSA Course Registration System (The unsafe version of Open Registration)");
        System.out.println("============================================================================\n");

        while (true) {
            if (system.getCurrentUser() == null) {
                login();
                if (system.getCurrentUser() == null) {
                    continue;
                }
            }

            while (system.getCurrentUser() != null) {
                User currentUser = system.getCurrentUser();
                System.out.print("Select an option: ");
                if (!scanner.hasNextLine()) {
                    scanner.close();
                    return;
                }
                String choice = scanner.nextLine().trim();

                if (currentUser instanceof Student) {
                    switch (choice) {
                        case "1":
                            viewAvailableCourses();
                            break;
                        case "2":
                            searchCourse();
                            break;
                        case "3":
                            registerCourse();
                            break;
                        case "4":
                            dropCourse();
                            break;
                        case "5":
                            viewRegisteredCourses();
                            break;
                        case "6":
                            logout();
                            break;
                        default:
                            System.out.println("Invalid option. Please try again.");
                            break;
                    }
                } else if (currentUser instanceof StaffMember) {
                    switch (choice) {
                        case "1":
                            addCourse();
                            break;
                        case "2":
                            removeCourse();
                            break;
                        case "3":
                            updateCourse();
                            break;
                        case "4":
                            logout();
                            break;
                        default:
                            System.out.println("Invalid option. Please try again.");
                            break;
                    }
                }

                if (system.getCurrentUser() != null) {
                    system.getCurrentUser().showMenu();
                }
            }
        }
    }

    public void login() {
        System.out.print("Enter your ID (or 'exit' to quit): ");
        if (!scanner.hasNextLine()) {
            scanner.close();
            System.exit(0);
        }
        String userId = scanner.nextLine().trim();
        if (userId.equalsIgnoreCase("exit")) {
            System.out.println("Goodbye!");
            scanner.close();
            System.exit(0);
        }

        User user = system.login(userId);
        if (user == null) {
            System.out.println("Invalid ID");
        } else {
            user.displayInfo();
            user.showMenu();
        }
    }

    public boolean logout() {
        System.out.print("Are you sure you want to log out? (Y/N): ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String choice = scanner.nextLine().trim();
        if (choice.equalsIgnoreCase("Y")) {
            system.logout();
            System.out.println("Logged out successfully.\n");
            return true;
        } else {
            System.out.println("Log out cancelled.");
            return false;
        }
    }

    public void viewAvailableCourses() {
        if (system.getNumCourses() == 0) {
            System.out.println("No courses available");
            return;
        }
        system.displayAvailableCourses();
    }

    public void searchCourse() {
        if (system.getNumCourses() == 0) {
            System.out.println("No courses available");
            return;
        }

        while (true) {
            System.out.print("Enter course ID (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String courseId = scanner.nextLine().trim();
            if (courseId.equalsIgnoreCase("C")) {
                return;
            }

            Course course = system.findCourse(courseId);
            if (course != null) {
                System.out.println("\n--- Course Details ---");
                course.displayInfo();
                return;
            } else {
                System.out.println("Course not found");
            }
        }
    }

    public void registerCourse() {
        User currentUser = system.getCurrentUser();
        if (!(currentUser instanceof Student)) {
            return;
        }
        Student student = (Student) currentUser;

        if (system.getNumCourses() == 0) {
            System.out.println("No courses available");
            return;
        }

        while (true) {
            system.displayAvailableCourses();
           Course course = null;
            while (course == null) {
                System.out.print("Enter course ID to register (or 'C' to cancel): ");
                String courseId = scanner.nextLine().trim();
                if (courseId.equalsIgnoreCase("C")) {
                    return;
                }
                course = system.findCourse(courseId);
                if (course == null) {
                    System.out.println("Course not found");  
                }
            }

            if (student.isAlreadyRegistered(course.getCourseId())) {
                System.out.println("Course already registered");
                continue;
            }

            int totalCredits = student.getTotalCreditHours();
            int courseCredits = course.getCreditHours();
            if (totalCredits + courseCredits > Student.MAX_CREDIT) {
                System.out.println("Credit hour limit exceeded");
                continue;
            }

            if (student.registerCourse(course)) {
                System.out.println("Successfully registered for " + course.getCourseId()
                        + " - " + course.getTitle());
                return;
            } else {
                System.out.println("Failed to register course.");
                return;
            }
        }
    }

    public void dropCourse() {
        User currentUser = system.getCurrentUser();
        if (!(currentUser instanceof Student)) {
            return;
        }
        Student student = (Student) currentUser;

        if (student.getNumRegistered() == 0) {
            System.out.println("No registered courses");
            return;
        }

        while (true) {
            if (student.getNumRegistered() == 0) {
                System.out.println("No registered courses");
                return;
            }

            viewRegisteredCourses();
            System.out.print("Enter course ID to drop (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String courseId = scanner.nextLine().trim();
            if (courseId.equalsIgnoreCase("C")) {
                return;
            }

            if (!student.isAlreadyRegistered(courseId)) {
                System.out.println("Course not found in registered courses.");
                continue;
            }

            System.out.print("Are you sure you want to drop " + courseId.toUpperCase() + "? (Y/N): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("Y")) {
                if (student.dropCourse(courseId)) {
                    System.out.println("Course dropped successfully: " + courseId.toUpperCase());
                } else {
                    System.out.println("Failed to drop course.");
                }
                return;
            } else {
                System.out.println("Drop cancelled.");
            }
        }
    }

    public void viewRegisteredCourses() {
        User currentUser = system.getCurrentUser();
        if (!(currentUser instanceof Student)) {
            return;
        }
        Student student = (Student) currentUser;

        int numRegistered = student.getNumRegistered();
        if (numRegistered == 0) {
            System.out.println("No registered courses");
            return;
        }

        Course[] registeredCourses = student.getRegisteredCourses();
        System.out.println("\n--- Registered Courses ---");
        for (int i = 0; i < numRegistered; i++) {
            System.out.print((i + 1) + ". ");
            registeredCourses[i].displayInfo();
        }
        System.out.println("Total credit hours: " + student.getTotalCreditHours());
    }

    public void addCourse() { //use case 8 aqila
        while (true) {
            System.out.println("\n--- Add Course ---");
            System.out.print("Enter course ID (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String courseId = scanner.nextLine().trim();
            if (courseId.equalsIgnoreCase("C")) {
                return;
            }

            System.out.print("Enter course title (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String title = scanner.nextLine().trim();
            if (title.equalsIgnoreCase("C")) {
                return;
            }

            System.out.print("Enter credit hours (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String creditInput = scanner.nextLine().trim();
            if (creditInput.equalsIgnoreCase("C")) {
                return;
            }

            if (system.findCourse(courseId) != null) {
                System.out.println("Course ID already exists"); // exception flow 4a
                continue;
            }

            int creditHours;
            try {
                creditHours = Integer.parseInt(creditInput);
            } catch (NumberFormatException e) {
                System.out.println("Error: Credit hours must be a positive whole number.");
                continue;
            }

            if (!system.validateCourse(courseId, title, creditHours)) {
                System.out.println("Error: All fields are required and credit hours must be a positive whole number."); // exception flow 4b
                continue;
            }

            Course newCourse = new Course(courseId.toUpperCase(), title, creditHours);
            if (system.addCourse(newCourse)) {
                System.out.print("Course added successfully: ");
                newCourse.displayInfo();
                return;
            } else {
                System.out.println("Failed to add course. Please check the course details.");
            }
        }
    }

    public void removeCourse() { //use case 9 aqila
        if (system.getNumCourses() == 0) {
            System.out.println("No courses available");
            return;
        }

        while (true) {
            if (system.getNumCourses() == 0) {
                System.out.println("No courses available");
                return;
            }

            system.displayAvailableCourses();
            System.out.print("Enter course ID to remove (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String courseId = scanner.nextLine().trim();
            if (courseId.equalsIgnoreCase("C")) {
                return;
            }

            Course course = system.findCourse(courseId);
            if (course == null) {
                System.out.println("Course not found");
                continue;
            }

            System.out.print("Are you sure you want to remove " + course.getCourseId()
                    + " - " + course.getTitle() + "? (Y/N): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("Y")) {
                if (system.removeCourse(course.getCourseId())) {
                    System.out.println("Course removed successfully: " + course.getCourseId()
                            + " - " + course.getTitle());
                } else {
                    System.out.println("Failed to remove course.");
                }
                return;
            } else {
                System.out.println("Removal cancelled."); // alt flow 6a: back to step2
            }
        }
    }

    public void updateCourse() { //use case 10 aqila
        if (system.getNumCourses() == 0) {
            System.out.println("No courses available");
            return;
        }

        system.displayAvailableCourses();
        Course course = null;
        while (course == null) {
            System.out.print("Enter course ID to update (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String courseId = scanner.nextLine().trim();
            if (courseId.equalsIgnoreCase("C")) {
                return;
            }

            course = system.findCourse(courseId);
            if (course == null) {
                System.out.println("Course not found");
            }
        }

        System.out.println("\n--- Current Course Information ---");
        course.displayInfo();

        while (true) {
            System.out.print("Enter new title (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String newTitle = scanner.nextLine().trim();
            if (newTitle.equalsIgnoreCase("C")) {
                return;
            }

            System.out.print("Enter new credit hours (or 'C' to cancel): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            
            String creditInput = scanner.nextLine().trim();
            if (creditInput.equalsIgnoreCase("C")) {
                return;
            }

            int newCreditHours;
            try {
                newCreditHours = Integer.parseInt(creditInput);
            } catch (NumberFormatException e) {
                System.out.println("Error: Credit hours must be a positive number.");
                continue;
            }

            if (system.updateCourse(course.getCourseId(), newTitle, newCreditHours)) {
                System.out.print("Course updated successfully: ");
                course.displayInfo();
                return;
            } else {
                System.out.println("Error: All fields are required and credit hours must be a positive number."); // exception flow 6a: back to step5
            }
        }
    }

    public static void main(String[] args) {
        MainMenu menu = new MainMenu();
        menu.run();
    }
}
