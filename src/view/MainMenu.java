package view;

import java.util.Scanner;

import controller.CourseRegistrationSystem;
import model.StaffMember;
import model.Student;
import model.User;

public class MainMenu {
    private static CourseRegistrationSystem system = new CourseRegistrationSystem();

    private static void startSystem(Scanner input) {
        system.loadUserData();
        showProgramHeader();

        User loggedInUser = null;
        while (loggedInUser == null) {
            promptID();
            String userId = input.nextLine().trim();
            loggedInUser = system.verifyID(userId);

            if (loggedInUser != null) {
                displayOptionsMenu(loggedInUser);
            } else {
                displayInvalidIDMsg();
            }
        }
    }

    private static void showProgramHeader() {
        System.out.println("\n============================================================================");
        System.out.println(" UMPSA Course Registration System (The unsafe version of Open Registration)");
        System.out.println("============================================================================\n");
    }

    private static void promptID() {
        System.out.print("Enter your ID: ");
    }

    private static void displayInvalidIDMsg() {
        System.out.println("Invalid ID");
    }

    private static void displayOptionsMenu(User user) {
        if (user instanceof Student) {
            System.out.println("\n--- Student Menu (ID: " + user.getUserId() + ") ---");
            System.out.println("1. View Available Courses");
            System.out.println("2. Search Course");
            System.out.println("3. Register Course");
            System.out.println("4. Drop Course");
            System.out.println("5. View Registered Courses");
            System.out.println("6. Log out");
        } else if (user instanceof StaffMember) {
            System.out.println("\n--- Staff Menu (ID: " + user.getUserId() + ") ---");
            System.out.println("1. Add Course");
            System.out.println("2. Remove Course");
            System.out.println("3. Update Course Information");
            System.out.println("4. Log out");
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        startSystem(input);
        input.close();
    }
}
