package model;

public class StaffMember extends User {
    public StaffMember(String userId, String name) {
        super(userId, name);
    }

    @Override
    public void showMenu() {
        System.out.println("\n--- Staff Menu (ID: " + userId + ", Name: " + name + ") ---"
                + "\n1. Add Course\n2. Remove Course\n3. Update Course Information\n4. Log out");
    }

    @Override
    public void displayInfo() {
        System.out.println("Staff ID: " + userId + " | Name: " + name);
    }
}
