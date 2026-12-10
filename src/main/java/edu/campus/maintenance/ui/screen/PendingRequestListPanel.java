package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Administrator;
import edu.campus.maintenance.support.RepairStatuses;

public final class PendingRequestListPanel extends RequestTablePanel {
    public PendingRequestListPanel(Runnable refresh, Runnable back) {
        super("Pending Request List", refresh, back);
    }

    public void bind(Administrator admin) {
        var requests = admin.viewPendingRequests();
        String description = requests.isEmpty()
                ? "No requests awaiting review"
                : "Filter: " + RepairStatuses.PENDING_REVIEW;
        bind(requests, description);
    }
}
