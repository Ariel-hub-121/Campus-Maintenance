package edu.campus.maintenance.test;

import edu.campus.maintenance.application.*;
import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.*;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.util.Set;
import java.util.stream.Collectors;

final class SkeletonTest {
    static void run() {
        DemoData.reset(); MemoryStore store = MemoryStore.shared();
        Checks.check(store.users().size() == 4 && store.equipment().size() == 6 && store.requests().size() == 7, "D0 counts");
        Checks.check(store.requests().stream().map(MaintenanceRequest::getRepairStatus).collect(Collectors.toSet())
                .equals(Set.copyOf(RepairStatuses.VALUES)), "all six String statuses seeded");
        Checks.check(store.requests().stream().map(MaintenanceRequest::getRequestId).distinct().count() == 7, "fixture unique IDs");
        Checks.check(store.requests().stream().allMatch(r -> store.equipment().contains(r.getEquipment()) && store.users().contains(r.getStudent())), "shared association identity");
        for (String location : new String[]{"A101", "A102", "B201"}) {
            Checks.check(Equipment.queryEquipment(location).size() == 2, "equipment by location " + location);
            Checks.check(Equipment.queryEquipment(location).stream().allMatch(e -> location.equals(e.getLocation())), "location binding");
        }
        Checks.check(Equipment.queryEquipment("unknown").isEmpty(), "unknown location empty");
        Checks.throwsType(UnsupportedOperationException.class, () -> store.requests().clear(), "store snapshots read-only");
        SessionContext session = new SessionContext();
        Checks.check(session.login("student01", "wrong").isEmpty(), "wrong credentials fail");
        Student student = (Student) session.login("student01", "DemoS01!").orElseThrow();
        Checks.check(student.getStudentId().equals("S001"), "student identity");
        verifyDuplicateConsent(store.equipment().get(0), store.equipment().get(1));
        RequestDraft draft = new RequestDraft(); draft.begin(student);
        Checks.check(draft.contactInfo().equals(student.getPhone()), "contact auto-fill");
        draft.confirmCurrentDuplicate(); draft.setDetails("OTHER", "description", "", "");
        Checks.check(!draft.allowDuplicate() && draft.contactInfo().isEmpty(), "edit resets consent and permits empty contact");
        Checks.check(student.getPhone().equals("0900-000-101"), "contact never writes account");
        draft.confirmCurrentDuplicate(); draft.setEquipment(store.equipment().getFirst());
        Checks.check(!draft.allowDuplicate(), "equipment edit resets consent");
        var candidate = new MaintenanceRequest(student, draft.equipment(), draft.category(), draft.description(), "", "");
        Checks.check(candidate.getRequestId() == null && candidate.getRequestDate() == null && candidate.getRepairStatus() == null, "candidate has no formal identity/status");
        Runnable[] todos = {
            candidate::validateRequiredFields, () -> MaintenanceRequest.validatePhoto(""),
            () -> MaintenanceRequest.checkDuplicateRequest(draft.equipment()),
            () -> MaintenanceRequest.getOpenRequestSummaries(draft.equipment()), candidate::createRequest,
            candidate::generateRequestId, candidate::initializeStatus, candidate::notifyAdministrator,
            () -> student.submitRequest(draft.equipment(), "OTHER", "description", "", "", false),
            student::cancelDraft
        };
        for (Runnable todo : todos) Checks.throwsType(FeatureNotImplementedException.class, todo, "TODO must fail explicitly");
        RequestFlow flow = new RequestFlow();
        Checks.throwsType(IllegalStateException.class, () -> flow.approvedSummaries(draft.equipment()), "summary authorization default closed");
        Checks.throwsType(FeatureNotImplementedException.class, () -> flow.cancel(student, draft), "unimplemented cancellation does not pretend success");
        Checks.check(draft.equipment() != null, "failed cancellation retains draft");
        for (User user : store.users()) if (user instanceof Administrator admin) {
            Checks.check(admin.viewPendingRequests().stream().map(MaintenanceRequest::getRequestId).collect(Collectors.toSet())
                    .equals(Set.of("MR-DEMO-001", "MR-DEMO-007")), "pending dynamically filtered");
            Checks.check(admin.getNotifications().isEmpty(), "no fake seeded notification");
            Checks.throwsType(FeatureNotImplementedException.class, () -> admin.receiveNotification(store.requests().getFirst()), "notification TODO explicit");
        }
        Checks.check(store.requests().size() == 7, "all blocked operations have zero persistence");
        for (String account : new String[]{"admin01", "admin02"}) {
            Checks.check(session.login(account, account.equals("admin01") ? "DemoA01!" : "DemoA02!").orElseThrow() instanceof Administrator, "admin role");
        }
        session.logout(); Checks.check(session.currentUser() == null, "session logout");
        draft.clear(); Checks.check(draft.equipment() == null && draft.contactInfo().isEmpty() && !draft.allowDuplicate(), "UI draft clear");
        DemoData.reset(); Checks.check(store.requests().size() == 7, "D0 reset is replacement, not append");
    }

    private static void verifyDuplicateConsent(Equipment equipment, Equipment replacement) {
        var draft = new RequestDraft();
        draft.setEquipment(equipment);
        draft.setDetails("OTHER", "Description", "Contact", "photo.png");
        draft.confirmCurrentDuplicate();
        draft.setEquipment(equipment);
        Checks.check(draft.allowDuplicate(), "AC08 writing back the same equipment preserves consent");
        draft.setDetails(new String("OTHER"), new String("Description"), new String("Contact"), new String("photo.png"));
        Checks.check(draft.allowDuplicate(), "AC08 writing back equal details preserves consent");

        draft.setEquipment(replacement);
        Checks.check(!draft.allowDuplicate(), "AC08 changing equipment resets consent");
        draft.confirmCurrentDuplicate();
        draft.setDetails("", "Description", "Contact", "photo.png");
        Checks.check(!draft.allowDuplicate(), "AC08 changing the category resets consent");
        draft.confirmCurrentDuplicate();
        draft.setDetails("", "Edited description", "Contact", "photo.png");
        Checks.check(!draft.allowDuplicate(), "AC08 changing the description resets consent");
        draft.confirmCurrentDuplicate();
        draft.setDetails("", "Edited description", "", "photo.png");
        Checks.check(!draft.allowDuplicate(), "AC08 clearing the contact resets consent");
        draft.confirmCurrentDuplicate();
        draft.setDetails("", "Edited description", "", "");
        Checks.check(!draft.allowDuplicate(), "AC08 removing the photo resets consent");
    }
}
