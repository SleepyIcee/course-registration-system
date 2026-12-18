package controller;

import java.util.List;

import model.Course;
import model.User;

public class CourseRegistrationSystem {
    private User[] users;
    private User currentUser;
    private List<Course> availableCourses;
    private List<Course> registeredCourses;
    DataStorage dataStorage = new DataStorage();

    public void loadUserData() {
        this.users = dataStorage.loadUsers();
    }

    public void setUsers(User[] users) {
        this.users = users;
    }

    public User verifyID(String userId) {
        User user = searchUser(userId);
        if (user != null) {
            this.currentUser = user;
        }
        return user;
    }

    public boolean login(String userId) {
        User user = verifyID(userId);
        if (user == null) {
            return false;
        } else {
            return true;
        }
    }

    private User searchUser(String userId) {
        if (users == null || userId == null || userId.trim().isEmpty()) {
            return null;
        }

        String trimmedId = userId.trim();
        for (int i = 0; i < users.length; i++) {
            User user = users[i];
            if (user != null && trimmedId.equals(user.getUserId())) {
                return user;
            }
        }
        return null;
    }
}
