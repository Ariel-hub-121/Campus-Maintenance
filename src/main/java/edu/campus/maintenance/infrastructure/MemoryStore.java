package edu.campus.maintenance.infrastructure;

import edu.campus.maintenance.domain.*;
import java.util.ArrayList;
import java.util.List;

/** Implementation plumbing. Single shared in-memory source; not a domain class. */
public final class MemoryStore {
    private static final MemoryStore SHARED = new MemoryStore();
    private final List<User> users = new ArrayList<>();
    private final List<Equipment> equipment = new ArrayList<>();
    private final List<MaintenanceRequest> requests = new ArrayList<>();
    private MemoryStore() { }
    public static MemoryStore shared() { return SHARED; }
    public synchronized List<User> users() { return List.copyOf(users); }
    public synchronized List<Equipment> equipment() { return List.copyOf(equipment); }
    public synchronized List<MaintenanceRequest> requests() { return List.copyOf(requests); }

    /** Fixture bootstrap only; not exposed by UI. Replaces the entire D0 dataset. */
    public synchronized void loadDemoData(List<User> users, List<Equipment> equipment,
                                          List<MaintenanceRequest> requests) {
        this.users.clear(); this.users.addAll(users);
        this.equipment.clear(); this.equipment.addAll(equipment);
        this.requests.clear(); this.requests.addAll(requests);
    }
    // TODO BR08: agree and implement the atomic persistence/unique-ID interface before creation.
    // There is intentionally no public save-success placeholder.
}
