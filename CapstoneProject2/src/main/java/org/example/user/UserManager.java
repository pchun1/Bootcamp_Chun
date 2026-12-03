package org.example.user;

import java.util.ArrayList;

public class UserManager {

    private final ArrayList<User> users;

    public UserManager() {
        this.users = new ArrayList<>();
        initializeUsers();
    }

    private void initializeUsers() {

        users.add(new User(
                "Jonathan", "jonathan123", "Employee"
        ));

        users.add(new User(
                "Paul", "paul123", "Manager"
        ));
    }

    public User login(String username, String password) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)
                    && user.verifyPassword(password)) {

                return user;
            }
        }

        return null;
    }

    // Returns the authenticated manager without changing the active session.
    public User authenticateManager(String username, String password) {

        User user = login(username, password);

        if (user != null && user.isManager()) {
            return user;
        }

        return null;
    }

    public boolean authorizeManager(String username, String password) {

        return authenticateManager(username, password) != null;
    }
}