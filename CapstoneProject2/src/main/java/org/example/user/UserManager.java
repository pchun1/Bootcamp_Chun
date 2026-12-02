package org.example.user;

import java.util.ArrayList;

public class UserManager {

    private final ArrayList<User> users;

    public UserManager() {
        this.users = new ArrayList<>();
        initializeUsers();
    }

    // Creates demonstration accounts for the restaurant terminal.
    private void initializeUsers() {

        users.add(new User(
                "employee", "employee123", "Employee"
        ));

        users.add(new User(
                "manager", "manager123", "Manager"
        ));
    }

    // Returns the matching user if the credentials are valid.
    public User login(String username, String password) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)
                    && user.verifyPassword(password)) {

                return user;
            }
        }

        return null;
    }

    // Verifies manager credentials without changing the current user.
    public boolean authorizeManager(String username, String password) {

        User user = login(username, password);

        return user != null && user.isManager();
    }
}