package controller;

import model.StaffMember;
import model.Student;
import model.User;

public class DataStorage {
    private User[] users = new User[100];

    public DataStorage() {
        users[0] = new Student("CA25110");
        users[1] = new Student("CA25111");
        users[2] = new Student("CA25112");
        users[3] = new StaffMember("S001");
        users[4] = new StaffMember("S002");
    }

    public User[] loadUsers() {
        return users;
    }
}
