package edu.campus.maintenance.application;

import edu.campus.maintenance.domain.User;
import edu.campus.maintenance.infrastructure.MemoryStore;
import java.util.Optional;

/** Minimal demo session; UI uses the actual authenticated object's subtype as role. */
public final class SessionContext {
    private User currentUser;
    public Optional<User> login(String username, String password) {
        logout();
        currentUser = MemoryStore.shared().users().stream()
                .filter(u -> Boolean.TRUE.equals(u.login(username, password))).findFirst().orElse(null);
        return Optional.ofNullable(currentUser);
    }
    public User currentUser() { return currentUser; }
    public void logout() {
        if (currentUser != null) currentUser.logout();
        currentUser = null;
    }
}
