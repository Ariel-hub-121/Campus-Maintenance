package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Administrator;

public final class NotificationListPanel extends RequestTablePanel {
    public NotificationListPanel(Runnable refresh, Runnable back) { super("Notification List", refresh, back); }
    public void bind(Administrator admin) {
        bind(admin.getNotifications(), admin.getAdminId() + ": actual in-app records (delivery TODO)");
    }
}
