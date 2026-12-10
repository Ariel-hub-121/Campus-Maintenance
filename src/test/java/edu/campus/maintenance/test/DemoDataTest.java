package edu.campus.maintenance.test;

import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.Administrator;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.domain.User;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.IssueCategories;
import edu.campus.maintenance.support.RepairStatuses;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Member A (P02): the single D0 baseline (Demo specification chapter 5) that B,
 * C, D and E all test against.
 * Run alone: java -cp build/classes:build/test-classes
 * edu.campus.maintenance.test.DemoDataTest
 */
public final class DemoDataTest {
    private DemoDataTest() {
    }

    public static void main(String[] args) {
        run();
        System.out.println("PASS DemoDataTest assertions=" + Checks.assertions);
    }

    static void run() {
        baseline();
        associationsShareOneSource();
        openRequestBaseline();
        resetReplacesInsteadOfAccumulating();
    }

    private static void baseline() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        List<User> users = store.users();
        Checks.check(users.size() == 4, "4 accounts");
        Checks.check(users.stream().filter(u -> u instanceof Student).count() == 2, "2 students");
        Checks.check(users.stream().filter(u -> u instanceof Administrator).count() == 2, "2 administrators");
        Checks.check(users.stream().map(User::getUsername).distinct().count() == 4, "usernames unique");
        Checks.check(users.stream().map(User::getUserId).distinct().count() == 4, "user ids unique");
        Checks.check(users.stream().allMatch(u -> !u.getName().isBlank() && !u.getPhone().isBlank()),
                "every account has a name and phone");

        Checks.check(store.equipment().size() == 6, "6 equipment");
        Checks.check(store.equipment().stream().map(Equipment::getEquipmentId).distinct().count() == 6,
                "equipment ids unique");
        Set<String> locations = store.equipment().stream().map(Equipment::getLocation)
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        Checks.check(locations.equals(Set.of("A101", "A102", "B201")), "3 fixed locations");
        for (String location : locations) {
            Checks.check(store.equipment().stream().filter(e -> e.getLocation().equals(location)).count() == 2,
                    location + " holds 2 items");
        }

        List<MaintenanceRequest> requests = store.requests();
        Checks.check(requests.size() == 7, "7 requests");
        List<String> ids = requests.stream().map(MaintenanceRequest::getRequestId).toList();
        Checks.check(ids.equals(List.of("MR-DEMO-001", "MR-DEMO-002", "MR-DEMO-003", "MR-DEMO-004",
                "MR-DEMO-005", "MR-DEMO-006", "MR-DEMO-007")), "fixture ids are MR-DEMO-001..007 in order");
        Checks.check(requests.stream().map(MaintenanceRequest::getRepairStatus).collect(Collectors.toSet())
                .equals(Set.copyOf(RepairStatuses.VALUES)), "all six statuses appear");
        Checks.check(requests.stream().allMatch(r -> RepairStatuses.VALUES.contains(r.getRepairStatus())
                && IssueCategories.VALUES.contains(r.getIssueCategory())), "only fixed category/status values");
        Checks.check(requests.stream().allMatch(r -> r.getDescription() != null && !r.getDescription().isBlank()),
                "descriptions present");
        LocalDateTime previous = LocalDateTime.MIN;
        for (MaintenanceRequest request : requests) {
            Checks.check(request.getRequestDate().isAfter(previous),
                    request.getRequestId() + " date strictly increases");
            previous = request.getRequestDate();
        }
        Checks.check(requests.getFirst().getRequestDate().equals(LocalDateTime.of(2026, 12, 8, 9, 0)),
                "fixed fixture start time");
    }

    private static void associationsShareOneSource() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        for (MaintenanceRequest request : store.requests()) {
            Checks.check(store.users().stream().anyMatch(u -> u == request.getStudent()),
                    request.getRequestId() + " student is the store's own object");
            Checks.check(store.equipment().stream().anyMatch(e -> e == request.getEquipment()),
                    request.getRequestId() + " equipment is the store's own object");
        }
        for (String location : new String[] { "A101", "A102", "B201" }) {
            Checks.check(MemoryStore.shared().equipment().containsAll(Equipment.queryEquipment(location)),
                    "queries use the same source");
        }
    }

    /**
     * The exact baseline P05/P11 depend on: pending list, notifications, and
     * open-request counts per equipment.
     */
    private static void openRequestBaseline() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        for (User user : store.users())
            if (user instanceof Administrator admin) {
                Set<String> pending = admin.viewPendingRequests().stream().map(MaintenanceRequest::getRequestId)
                        .collect(Collectors.toSet());
                Checks.check(pending.equals(Set.of("MR-DEMO-001", "MR-DEMO-007")),
                        admin.getAdminId() + " sees exactly 001 and 007 as pending");
                Checks.check(admin.getNotifications().isEmpty(), admin.getAdminId() + " starts with 0 notifications");
            }
        Map<String, Long> open = store.requests().stream()
                .filter(r -> RepairStatuses.OPEN.contains(r.getRepairStatus()))
                .collect(Collectors.groupingBy(r -> r.getEquipment().getEquipmentId(), Collectors.counting()));
        Checks.check(open.equals(Map.of("EQ-A101-AC01", 4L, "EQ-B201-N01", 1L)),
                "open requests exist only for EQ-A101-AC01 (4) and EQ-B201-N01 (1)");
        Set<String> a101ac = store.requests().stream()
                .filter(r -> r.getEquipment().getEquipmentId().equals("EQ-A101-AC01"))
                .map(MaintenanceRequest::getRepairStatus).collect(Collectors.toSet());
        Checks.check(a101ac.equals(Set.copyOf(RepairStatuses.OPEN)), "EQ-A101-AC01 carries all four open statuses");
        Set<String> a102l = store.requests().stream()
                .filter(r -> r.getEquipment().getEquipmentId().equals("EQ-A102-L01"))
                .map(MaintenanceRequest::getRepairStatus).collect(Collectors.toSet());
        Checks.check(a102l.equals(Set.of("COMPLETED", "REJECTED")), "EQ-A102-L01 carries only the two closed statuses");
        Checks.check(store.requests().stream().noneMatch(r -> r.getEquipment().getEquipmentId().equals("EQ-A101-P01")
                || r.getEquipment().getEquipmentId().equals("EQ-A102-D01")
                || r.getEquipment().getEquipmentId().equals("EQ-B201-P01")),
                "the other three equipment have no requests at all");
    }

    private static void resetReplacesInsteadOfAccumulating() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        List<MaintenanceRequest> first = store.requests();
        for (int i = 0; i < 3; i++)
            DemoData.reset();
        Checks.check(store.users().size() == 4 && store.equipment().size() == 6 && store.requests().size() == 7,
                "repeated reset keeps 4 / 6 / 7");
        Checks.check(store.requests().getFirst() != first.getFirst(), "reset builds a fresh object graph");
        for (int i = 0; i < first.size(); i++) {
            MaintenanceRequest a = first.get(i), b = store.requests().get(i);
            Checks.check(a.getRequestId().equals(b.getRequestId()) && a.getRepairStatus().equals(b.getRepairStatus())
                    && a.getRequestDate().equals(b.getRequestDate())
                    && a.getIssueCategory().equals(b.getIssueCategory())
                    && a.getEquipment().getEquipmentId().equals(b.getEquipment().getEquipmentId())
                    && a.getStudent().getUserId().equals(b.getStudent().getUserId()),
                    "reset is deterministic for " + a.getRequestId());
        }

        // a dirty store (extra equipment, missing requests) is fully replaced, never
        // merged
        List<Equipment> extra = new java.util.ArrayList<>(store.equipment());
        extra.add(new Equipment("EQ-TEST-X01", "測試設備", "TEST", "Z999"));
        store.loadDemoData(store.users(), extra, List.of());
        Checks.check(store.equipment().size() == 7 && store.requests().isEmpty(), "dirty store prepared");
        DemoData.reset();
        Checks.check(store.equipment().size() == 6 && store.requests().size() == 7
                && Equipment.queryEquipment("Z999").isEmpty(), "reset discards a dirty store completely");
        Checks.check(store.users().stream().filter(u -> u instanceof Administrator).map(u -> (Administrator) u)
                .allMatch(a -> a.getNotifications().isEmpty()), "reset leaves notifications at 0");
    }
}
