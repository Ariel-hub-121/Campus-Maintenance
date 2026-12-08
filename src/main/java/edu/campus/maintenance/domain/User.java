package edu.campus.maintenance.domain;

import java.util.Objects;

public abstract class User {
    private final String userId;
    private final String username;
    private final String password;
    private final String name;
    private final String phone;

    /** Implementation supplement: construction; demo credentials only. */
    protected User(String userId, String username, String password, String name, String phone) {
        this.userId = Objects.requireNonNull(userId);
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
        this.name = Objects.requireNonNull(name);
        this.phone = Objects.requireNonNull(phone);
    }

    /** Minimal UC07 demo credential check; the application owns the active session. */
    public Boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    /** The application also clears SessionContext when logging out. No account mutation. */
    public void logout() { /* No domain session state to clear; see SessionContext.logout(). */ }

    public String getName() { return name; }
    public String getPhone() { return phone; }

    /** Implementation supplement: identifiers for fixture checks and UI. */
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
}
