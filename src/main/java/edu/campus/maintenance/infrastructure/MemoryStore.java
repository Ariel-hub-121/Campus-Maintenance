package edu.campus.maintenance.infrastructure;

import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.support.RepairStatuses;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Implementation plumbing. Single shared in-memory source; not a domain class. */
public final class MemoryStore {
    private static final MemoryStore SHARED = new MemoryStore();
    private final List<User> users = new ArrayList<>();
    private final List<Equipment> equipment = new ArrayList<>();
    private final List<MaintenanceRequest> requests = new ArrayList<>();
    private int nextRequestSequence = 1;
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
        this.nextRequestSequence = 1;
    }

    /** Allocates a request ID guaranteed unique against all requests currently in this shared store. */
    public synchronized String allocateRequestId() {
        String candidate;
        do {
            candidate = "MR-%04d".formatted(nextRequestSequence++);
        } while (hasRequestId(candidate));
        return candidate;
    }

    public synchronized boolean hasRequestId(String requestId) {
        if (requestId == null || requestId.isBlank()) return false;
        return requests.stream().anyMatch(r -> requestId.equals(r.getRequestId()));
    }

    public synchronized boolean containsRequest(MaintenanceRequest request) {
        return request != null && requests.contains(request);
    }

    /**
     * Formal persistence contract (P00 G03).
     * Persists a validated new MaintenanceRequest exactly once; does not send notifications.
     */
    public synchronized void saveNew(MaintenanceRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        String id = request.getRequestId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Formal request must have a non-blank requestId");
        }
        if (request.getRequestDate() == null) {
            throw new IllegalArgumentException("Formal request must have a requestDate");
        }
        if (!RepairStatuses.PENDING_REVIEW.equals(request.getRepairStatus())) {
            throw new IllegalArgumentException("New formal request must start in PENDING_REVIEW status");
        }
        if (request.getStudent() == null || request.getEquipment() == null) {
            throw new IllegalArgumentException("Formal request must reference student and equipment");
        }
        if (requests.contains(request) || hasRequestId(id)) {
            throw new IllegalStateException("Duplicate request or requestId: " + id);
        }
        requests.add(request);
    }
}
