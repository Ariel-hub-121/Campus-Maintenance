package edu.campus.maintenance.domain;

import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.FeatureNotImplementedException;
import edu.campus.maintenance.support.RepairStatuses;
import java.util.ArrayList;
import java.util.List;

public final class Administrator extends User {
    private final String adminId;
    // Implementation of the notifies association; not an extra Notification domain class.
    private final List<MaintenanceRequest> notifications = new ArrayList<>();

    /** Implementation supplement. */
    public Administrator(String userId, String username, String password, String name,
                         String phone, String adminId) {
        super(userId, username, password, name, phone);
        this.adminId = java.util.Objects.requireNonNull(adminId);
    }

    public void receiveNotification(MaintenanceRequest request) {
        // TODO BR10: accept a saved request once; preserve the notifies association.
        throw new FeatureNotImplementedException("Administrator.receiveNotification");
    }

    /** Demo support: current administrator's actual notification associations. */
    public List<MaintenanceRequest> getNotifications() { return List.copyOf(notifications); }

    /** UC03 demo query, not a maintained pending-list data structure. */
    public List<MaintenanceRequest> viewPendingRequests() {
        return MemoryStore.shared().requests().stream()
                .filter(r -> RepairStatuses.PENDING_REVIEW.equals(r.getRepairStatus())).toList();
    }

    /** Implementation supplement. */
    public String getAdminId() { return adminId; }
}
