package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Administrator;

public final class PendingRequestListPanel extends RequestTablePanel {
    public PendingRequestListPanel(Runnable refresh, Runnable back) { super("Pending Request List", refresh, back); }
    public void bind(Administrator admin) { bind(admin.viewPendingRequests(), "Filter: PENDING_REVIEW"); }
}
