package edu.campus.maintenance.domain;

import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.RepairStatuses;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Administrator extends User {
    private final String adminId;
    // Implementation of the notifies association; not an extra Notification domain class.
    private final List<MaintenanceRequest> notifications = new ArrayList<>();

    /** Implementation supplement. */
    public Administrator(String userId, String username, String password, String name,
                         String phone, String adminId) {
        super(userId, username, password, name, phone);
        this.adminId = Objects.requireNonNull(adminId);
    }

    public void receiveNotification(MaintenanceRequest request) {
        if (request == null || request.getRequestId() == null || !MemoryStore.shared().containsRequest(request)) {
            throw new IllegalArgumentException("Notification requires a formally saved MaintenanceRequest");
        }
        synchronized (notifications) {
            boolean alreadyReceived = notifications.stream()
                    .anyMatch(existing -> request.getRequestId().equals(existing.getRequestId()));
            if (!alreadyReceived) {
                notifications.add(request);
            }
        }
    }

    /** Demo support: current administrator's actual notification associations. */
    public List<MaintenanceRequest> getNotifications() {
        synchronized (notifications) {
            return List.copyOf(notifications);
        }
    }

    /** UC03 demo query, not a maintained pending-list data structure. */
    public List<MaintenanceRequest> viewPendingRequests() {
        return MemoryStore.shared().requests().stream()
                .filter(r -> RepairStatuses.PENDING_REVIEW.equals(r.getRepairStatus())).toList();
    }

    /** Implementation supplement. */
    public String getAdminId() { return adminId; }
}
