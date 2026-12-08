package edu.campus.maintenance.application;

import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.util.List;
import java.util.Map;

/** Implementation-layer adapter. These new contracts require team review; domain signatures stay intact. */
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
        // submitRequest is the sole future final-submit entry; no creation on preview.
        return student.submitRequest(draft.equipment(), draft.category(), draft.description(),
                draft.contactInfo(), draft.photoPath(), draft.allowDuplicate());
    }
    public void cancel(Student student, RequestDraft draft) {
        student.cancelDraft(); // Throws TODO until the real cancellation integration is implemented.
        draft.clear();
    }
    private MaintenanceRequest candidate(Student student, RequestDraft draft) {
        return new MaintenanceRequest(student, draft.equipment(), draft.category(), draft.description(),
                draft.contactInfo(), draft.photoPath());
    }
}
