package edu.campus.maintenance.application;

import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Implementation-layer adapter. Shared contracts defined in P00 G01–G06; domain signatures stay intact. */
public final class RequestFlow {
    public Boolean validateDetails(Student student, RequestDraft draft) {
        return candidate(student, draft).validateRequiredFields();
    }

    public Boolean validatePhoto(String path) { return MaintenanceRequest.validatePhoto(path); }

    public Boolean checkDuplicate(Equipment equipment) {
        return MaintenanceRequest.checkDuplicateRequest(equipment);
    }

    /** Until approval, student UI must use only checkDuplicate; never call this adapter. */
    public List<Map<String, Object>> approvedSummaries(Equipment equipment) {
        throw new IllegalStateException("摘要授權待確認；目前僅允許有／無未結案提醒。TODO BR06");
    }

    public MaintenanceRequest confirm(Student student, RequestDraft draft) {
        // submitRequest is the sole final-submit entry; no creation on preview.
        return student.submitRequest(draft.equipment(), draft.category(), draft.description(),
                draft.contactInfo(), draft.photoPath(), draft.allowDuplicate());
    }

    /**
     * Diagnoses exact failure reason before invoking Student.submitRequest once,
     * and verifies formal-store membership plus actual per-administrator notifications (P00 G05/G06).
     */
    public SubmissionOutcome submit(Student student, RequestDraft draft) {
        if (!Boolean.TRUE.equals(validateDetails(student, draft))) {
            return SubmissionOutcome.failure(SubmissionOutcome.Status.MISSING_REQUIRED_FIELDS,
                    "Required fields are incomplete.");
        }
        if (!Boolean.TRUE.equals(validatePhoto(draft.photoPath()))) {
            return SubmissionOutcome.failure(SubmissionOutcome.Status.INVALID_PHOTO,
                    "Attached photo is unreadable or not a valid JPEG/PNG.");
        }
        if (Boolean.TRUE.equals(checkDuplicate(draft.equipment())) && !Boolean.TRUE.equals(draft.allowDuplicate())) {
            return SubmissionOutcome.failure(SubmissionOutcome.Status.UNCONFIRMED_DUPLICATE,
                    "Open maintenance request exists for the selected equipment.");
        }
        MaintenanceRequest saved = confirm(student, draft);
        if (saved == null || !MemoryStore.shared().containsRequest(saved)) {
            return SubmissionOutcome.failure(SubmissionOutcome.Status.REJECTED,
                    "Submission did not pass final validation or persistence.");
        }
        return SubmissionOutcome.created(saved, actualNotificationResults(saved));
    }

    /** Returns truthful per-administrator delivery status verified against each administrator's notifies set. */
    public Map<String, Boolean> actualNotificationResults(MaintenanceRequest request) {
        if (request == null || request.getRequestId() == null) {
            return Map.of();
        }
        Map<String, Boolean> results = new LinkedHashMap<>();
        for (User user : MemoryStore.shared().users()) {
            if (user instanceof Administrator admin) {
                boolean received = admin.getNotifications().stream()
                        .anyMatch(item -> request.getRequestId().equals(item.getRequestId()));
                results.put(admin.getAdminId(), received);
            }
        }
        return Collections.unmodifiableMap(results);
    }

    public void cancel(Student student, RequestDraft draft) {
        student.cancelDraft();
        draft.clear();
    }

    private MaintenanceRequest candidate(Student student, RequestDraft draft) {
        return new MaintenanceRequest(student, draft.equipment(), draft.category(), draft.description(),
                draft.contactInfo(), draft.photoPath());
    }
}
