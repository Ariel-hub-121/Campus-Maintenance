package edu.campus.maintenance.test;

import edu.campus.maintenance.application.*;
import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.IssueCategories;
import java.util.List;
import java.util.Map;

final class NotificationTest {
    static void run() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        Equipment eq = store.equipment().getFirst();
        List<Administrator> admins = store.users().stream()
                .filter(Administrator.class::isInstance)
                .map(Administrator.class::cast)
                .toList();
        Checks.check(admins.size() == 2, "D0 seeds two administrators");

        MaintenanceRequest candidate = new MaintenanceRequest(
                student, eq, IssueCategories.ELECTRICAL, "通知測試描述", "", "");
        Checks.throwsType(IllegalStateException.class, candidate::notifyAdministrator,
                "notifyAdministrator blocked before formal save");
        Checks.throwsType(IllegalArgumentException.class, () -> admins.getFirst().receiveNotification(candidate),
                "receiveNotification rejects unsaved candidate");
        for (Administrator admin : admins) {
            Checks.check(admin.getNotifications().isEmpty(), "failed notification leaves admin notifications empty");
        }

        // Formal creation saves first and delivers once to every administrator (even while logged out)
        MaintenanceRequest saved = candidate.createRequest();
        Checks.check(saved != null && store.containsRequest(saved), "request saved before notifications");
        for (Administrator admin : admins) {
            Checks.check(admin.getNotifications().size() == 1
                    && admin.getNotifications().getFirst() == saved,
                    "admin " + admin.getAdminId() + " received the exact saved request once");
            Checks.check(admin.viewPendingRequests().size() == 3
                    && admin.viewPendingRequests().stream().anyMatch(r -> saved.getRequestId().equals(r.getRequestId())),
                    "pending query dynamically grows 2 -> 3 with same request ID");
        }

        // Truthful notification results map (G06)
        RequestFlow flow = new RequestFlow();
        Map<String, Boolean> results = flow.actualNotificationResults(saved);
        Checks.check(results.size() == 2 && Boolean.TRUE.equals(results.get("A001"))
                && Boolean.TRUE.equals(results.get("A002")),
                "actualNotificationResults verifies A001 and A002 delivery");

        // Re-invoking notifyAdministrator or receiveNotification must not duplicate notifications
        saved.notifyAdministrator();
        admins.getFirst().receiveNotification(saved);
        for (Administrator admin : admins) {
            Checks.check(admin.getNotifications().size() == 1,
                    "repeated notification delivery does not duplicate for " + admin.getAdminId());
            Checks.check(admin.viewPendingRequests().size() == 3,
                    "repeated pending query stays at 3");
        }

        DemoData.reset();
        Checks.check(store.requests().size() == 7, "reset restores D0 request count");
        for (User user : store.users()) {
            if (user instanceof Administrator admin) {
                Checks.check(admin.getNotifications().isEmpty(), "reset clears notifications back to 0");
                Checks.check(admin.viewPendingRequests().size() == 2, "reset restores pending count to 2");
            }
        }
    }
}
