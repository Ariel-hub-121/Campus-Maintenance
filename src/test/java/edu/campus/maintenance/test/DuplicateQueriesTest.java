package edu.campus.maintenance.test;

import edu.campus.maintenance.business.DuplicateQueries;
import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.IssueCategories;
import edu.campus.maintenance.support.RepairStatuses;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

final class DuplicateQueriesTest {
    static void run() {
        DemoData.reset();
        var store = MemoryStore.shared();
        var users = store.users();
        var catalog = store.equipment();
        var student = users.stream().filter(Student.class::isInstance).map(Student.class::cast)
                .findFirst().orElseThrow();
        var projector = catalog.getFirst();
        var sameId = new Equipment(projector.getEquipmentId(), projector.getEquipmentName(),
                projector.getEquipmentType(), projector.getLocation());
        var otherProjector = catalog.stream()
                .filter(item -> item.getEquipmentId().equals("EQ-B201-P01")).findFirst().orElseThrow();
        var expected = Map.of(
                RepairStatuses.PENDING_REVIEW, true,
                RepairStatuses.APPROVED, true,
                RepairStatuses.PENDING, true,
                RepairStatuses.IN_PROGRESS, true,
                RepairStatuses.COMPLETED, false,
                RepairStatuses.REJECTED, false);

        try {
            for (var entry : expected.entrySet()) {
                String status = entry.getKey();
                var existing = MaintenanceRequest.demoFixture("MR-CHECK", student, projector,
                        IssueCategories.OTHER, "Existing projector request", LocalDateTime.of(2026, 12, 8, 9, 0), status);
                store.loadDemoData(users, catalog, List.of(existing));

                Checks.check(entry.getValue().equals(MaintenanceRequest.checkDuplicateRequest(sameId)),
                        "P05 match by equipment ID for " + status);
                Checks.check(Boolean.FALSE.equals(DuplicateQueries.hasOpenRequest(otherProjector)),
                        "P05 different equipment ID does not match " + status);
            }

            store.loadDemoData(users, catalog, List.of());
            Checks.check(Boolean.FALSE.equals(DuplicateQueries.hasOpenRequest(projector)), "P05 empty store has no duplicate");
            Checks.check(Boolean.FALSE.equals(DuplicateQueries.hasOpenRequest(null)), "P05 no equipment has no duplicate");
        } finally {
            DemoData.reset();
        }
    }
}
