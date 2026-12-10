package edu.campus.maintenance.test;

import edu.campus.maintenance.application.*;
import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.*;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import javax.imageio.ImageIO;

final class SubmissionIntegrationTest {
    static void run() throws Exception {
        testRequiredFieldsAndPhotoDelegation();
        testPersistenceContractAndIdUniqueness();
        testCreateRequestAndZeroSideEffectFailure();
        testSubmitDiagnosticsAndCancelHook();
        testSuccessfulSubmitWithoutOpenDuplicate();
    }

    private static void testRequiredFieldsAndPhotoDelegation() throws Exception {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        Equipment validEquipment = store.equipment().getFirst();
        Equipment unregistered = new Equipment("EQ-FAKE-999", "未登錄設備", "OTHER", "Z999");

        Checks.check(Boolean.TRUE.equals(new MaintenanceRequest(
                student, validEquipment, IssueCategories.ELECTRICAL, "投影機無法啟動。", "", "").validateRequiredFields()),
                "valid catalog equipment, category, and description pass");
        Checks.check(Boolean.FALSE.equals(new MaintenanceRequest(
                student, null, IssueCategories.ELECTRICAL, "描述", "", "").validateRequiredFields()),
                "null equipment fails required validation");
        Checks.check(Boolean.FALSE.equals(new MaintenanceRequest(
                student, unregistered, IssueCategories.ELECTRICAL, "描述", "", "").validateRequiredFields()),
                "non-catalog equipment fails required validation");
        Checks.check(Boolean.FALSE.equals(new MaintenanceRequest(
                student, validEquipment, "UNKNOWN_CAT", "描述", "", "").validateRequiredFields()),
                "unknown category fails required validation");
        Checks.check(Boolean.FALSE.equals(new MaintenanceRequest(
                student, validEquipment, IssueCategories.ELECTRICAL, "   \t\n ", "", "").validateRequiredFields()),
                "whitespace-only description fails required validation");

        Path tempDir = Files.createTempDirectory("campus-sub-test-");
        Path validPng = tempDir.resolve("valid.png");
        Path validJpg = tempDir.resolve("valid.JPG");
        Path invalidGif = tempDir.resolve("invalid.gif");
        Path fakePng = tempDir.resolve("fake.png");
        Path corruptJpg = tempDir.resolve("corrupt.jpg");
        Path missingPng = tempDir.resolve("missing.png");
        try {
            BufferedImage img = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
            ImageIO.write(img, "png", validPng.toFile());
            ImageIO.write(img, "jpg", validJpg.toFile());
            ImageIO.write(img, "gif", invalidGif.toFile());
            Files.writeString(fakePng, "not a real png image", StandardCharsets.UTF_8);
            Files.write(corruptJpg, new byte[]{(byte) 0xFF, (byte) 0xD8, 0x00, 0x10});

            Checks.check(Boolean.TRUE.equals(MaintenanceRequest.validatePhoto("")), "empty photo optional");
            Checks.check(Boolean.TRUE.equals(MaintenanceRequest.validatePhoto(null)), "null photo optional");
            Checks.check(Boolean.TRUE.equals(MaintenanceRequest.validatePhoto(validPng.toString())), "valid png accepted");
            Checks.check(Boolean.TRUE.equals(MaintenanceRequest.validatePhoto(validJpg.toString())), "uppercase JPG accepted");
            Checks.check(Boolean.FALSE.equals(MaintenanceRequest.validatePhoto(invalidGif.toString())), "gif rejected");
            Checks.check(Boolean.FALSE.equals(MaintenanceRequest.validatePhoto(fakePng.toString())), "fake png rejected");
            Checks.check(Boolean.FALSE.equals(MaintenanceRequest.validatePhoto(corruptJpg.toString())), "corrupt jpg rejected");
            Checks.check(Boolean.FALSE.equals(MaintenanceRequest.validatePhoto(missingPng.toString())), "missing file rejected");
        } finally {
            Files.deleteIfExists(validPng);
            Files.deleteIfExists(validJpg);
            Files.deleteIfExists(invalidGif);
            Files.deleteIfExists(fakePng);
            Files.deleteIfExists(corruptJpg);
            Files.deleteIfExists(tempDir);
        }
    }

    private static void testPersistenceContractAndIdUniqueness() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        Equipment eq = store.equipment().getFirst();

        MaintenanceRequest unsaved = new MaintenanceRequest(student, eq, IssueCategories.ELECTRICAL, "測試", "", "");
        Checks.throwsType(IllegalArgumentException.class, () -> store.saveNew(unsaved), "saveNew rejects candidate without ID/date/status");

        MaintenanceRequest wrongStatus = MaintenanceRequest.demoFixture(
                "MR-NEW-WRONG", student, eq, IssueCategories.ELECTRICAL, "測試", LocalDateTime.now(), RepairStatuses.APPROVED);
        Checks.throwsType(IllegalArgumentException.class, () -> store.saveNew(wrongStatus), "saveNew requires PENDING_REVIEW");

        MaintenanceRequest duplicateSeedId = MaintenanceRequest.demoFixture(
                "MR-DEMO-001", student, eq, IssueCategories.ELECTRICAL, "重複 ID", LocalDateTime.now(), RepairStatuses.PENDING_REVIEW);
        Checks.throwsType(IllegalStateException.class, () -> store.saveNew(duplicateSeedId), "saveNew rejects duplicate seeded ID");

        String id1 = unsaved.generateRequestId();
        String id2 = new MaintenanceRequest(student, eq, IssueCategories.OTHER, "另一筆", "", "").generateRequestId();
        Checks.check(id1 != null && !id1.isBlank() && !id1.equals(id2), "generateRequestId produces unique IDs");
        Checks.check(!store.hasRequestId(id1), "generateRequestId alone does not persist");
        unsaved.initializeStatus();
        Checks.check(RepairStatuses.PENDING_REVIEW.equals(unsaved.getRepairStatus()), "initializeStatus sets PENDING_REVIEW");
        Checks.check(store.requests().size() == 7, "rejected saves leave D0 unchanged");
    }

    private static void testCreateRequestAndZeroSideEffectFailure() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        Equipment eq = store.equipment().getFirst();

        MaintenanceRequest invalid = new MaintenanceRequest(student, eq, IssueCategories.ELECTRICAL, "   ", "", "");
        Checks.check(invalid.createRequest() == null, "createRequest rejects invalid candidate");
        Checks.check(invalid.getRequestId() == null && invalid.getRequestDate() == null && invalid.getRepairStatus() == null,
                "failed createRequest assigns no formal ID/date/status");
        Checks.check(store.requests().size() == 7, "failed createRequest persists nothing");

        MaintenanceRequest valid = new MaintenanceRequest(student, eq, IssueCategories.ELECTRICAL, "投影機無法啟動。", "", "");
        MaintenanceRequest saved = valid.createRequest();
        Checks.check(saved == valid && store.containsRequest(saved), "createRequest persists request in shared store");
        Checks.check(saved.getRequestId() != null && saved.getRequestDate() != null
                && RepairStatuses.PENDING_REVIEW.equals(saved.getRepairStatus()),
                "created request has ID, timestamp, and PENDING_REVIEW");
        Checks.check(store.requests().size() == 8, "formal request count increments 7 -> 8");
        Checks.throwsType(IllegalStateException.class, valid::createRequest, "calling createRequest twice is rejected");
        Checks.check(store.requests().size() == 8, "duplicate createRequest call creates no extra record");
    }

    private static void testSubmitDiagnosticsAndCancelHook() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        Equipment eq = store.equipment().getFirst();
        RequestFlow flow = new RequestFlow();
        RequestDraft draft = new RequestDraft();
        draft.begin(student);

        // Missing required fields -> diagnosed without persistence
        draft.setEquipment(eq);
        draft.setDetails(IssueCategories.ELECTRICAL, "   ", "", "");
        SubmissionOutcome missing = flow.submit(student, draft);
        Checks.check(missing.status() == SubmissionOutcome.Status.MISSING_REQUIRED_FIELDS && !missing.isCreated(),
                "flow.submit diagnoses missing required fields");
        Checks.check(student.submitRequest(eq, IssueCategories.ELECTRICAL, "   ", "", "", false) == null,
                "Student.submitRequest returns null for invalid required fields");

        // Invalid photo -> diagnosed without persistence
        draft.setDetails(IssueCategories.ELECTRICAL, "有效描述", "", "Z:/definitely-missing-photo.png");
        SubmissionOutcome badPhoto = flow.submit(student, draft);
        Checks.check(badPhoto.status() == SubmissionOutcome.Status.INVALID_PHOTO && !badPhoto.isCreated(),
                "flow.submit diagnoses invalid photo");
        Checks.check(student.submitRequest(eq, IssueCategories.ELECTRICAL, "有效描述", "", "Z:/definitely-missing-photo.png", false) == null,
                "Student.submitRequest returns null for invalid photo");

        Equipment withOpenRequests = store.equipment().get(1);
        draft.setEquipment(withOpenRequests);
        draft.setDetails(IssueCategories.ELECTRICAL, "有效描述", "", "");
        var duplicate = flow.submit(student, draft);
        Checks.check(duplicate.status() == SubmissionOutcome.Status.UNCONFIRMED_DUPLICATE && !duplicate.isCreated(),
                "flow.submit requires confirmation for an open request on the same equipment");
        Checks.check(student.submitRequest(withOpenRequests, IssueCategories.ELECTRICAL, "有效描述", "", "", false) == null,
                "Student.submitRequest rejects an unconfirmed duplicate");

        // G04 cancel hook clears draft with zero side effects
        draft.confirmCurrentDuplicate();
        flow.cancel(student, draft);
        Checks.check(draft.equipment() == null && draft.category().isEmpty() && draft.description().isEmpty()
                && !draft.allowDuplicate(), "cancel clears draft completely");
        Checks.check(store.requests().size() == 7, "invalid submissions and cancel persist zero requests");
        for (User user : store.users()) {
            if (user instanceof Administrator admin) {
                Checks.check(admin.getNotifications().isEmpty(), "invalid submissions and cancel notify nobody");
            }
        }
    }

    private static void testSuccessfulSubmitWithoutOpenDuplicate() {
        DemoData.reset();
        var store = MemoryStore.shared();
        var student = (Student) new SessionContext().login("student01", "DemoS01!").orElseThrow();
        var draft = new RequestDraft();
        draft.begin(student);
        draft.setEquipment(store.equipment().get(2)); // This equipment has only closed requests in D0.
        draft.setDetails(IssueCategories.ELECTRICAL, "有效描述", "", "");
        try {
            var outcome = new RequestFlow().submit(student, draft);
            Checks.check(outcome.isCreated() && store.containsRequest(outcome.request()),
                    "normal submission proceeds when the equipment has only closed requests");
            Checks.check(store.requests().size() == 8, "one successful submission saves exactly one request");
        } finally {
            DemoData.reset();
        }
    }
}
