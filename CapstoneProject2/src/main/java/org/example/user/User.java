package org.example.user;

import org.mindrot.jbcrypt.BCrypt;

public class User {

    private final String username;
    private final String passwordHash;
    private final String role;

    public User(String username, String password, String role) {
        this.username = username;
        this.passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    // Checks the entered password against the stored hash.
    public boolean verifyPassword(String password) {
        return BCrypt.checkpw(password, passwordHash);
    }

    public boolean isManager() {
        return role.equalsIgnoreCase("Manager");
    }
}