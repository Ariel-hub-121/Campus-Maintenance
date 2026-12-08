package edu.campus.maintenance.domain;

import edu.campus.maintenance.support.FeatureNotImplementedException;
import edu.campus.maintenance.support.IssueCategories;
import edu.campus.maintenance.support.RepairStatuses;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class MaintenanceRequest {
    private String requestId;
    private String issueCategory;
    private String description;
    private String contactInfo;
    private String photoPath;
    private LocalDateTime requestDate;
    private String repairStatus;
    // Implementation of UML associations; location is obtained from Equipment.
    private final Student student;
    private final Equipment equipment;

    /** Implementation supplement: in-memory candidate, no formal ID/date/status. */
    public MaintenanceRequest(Student student, Equipment equipment, String category,
                              String description, String contactInfo, String photoPath) {
        this.student = Objects.requireNonNull(student);
        this.equipment = equipment;
        this.issueCategory = category;
        this.description = description;
        this.contactInfo = contactInfo;
        this.photoPath = photoPath;
    }

    /**
     * Implementation supplement: import a pre-existing fictional fixture, not UC01 creation.
     * Never invoked by the submission UI. It does not save or send notifications.
     */
    public static MaintenanceRequest demoFixture(String id, Student student, Equipment equipment,
            String category, String description, LocalDateTime date, String status) {
        if (!IssueCategories.VALUES.contains(category) || !RepairStatuses.VALUES.contains(status)) {
            throw new IllegalArgumentException("Unknown fixture category/status");
        }
        MaintenanceRequest result = new MaintenanceRequest(student, Objects.requireNonNull(equipment),
                category, description, "", "");
        result.requestId = Objects.requireNonNull(id);
        result.requestDate = Objects.requireNonNull(date);
        result.repairStatus = status;
        return result;
    }

    public Boolean validateRequiredFields() {
        // TODO BR02: valid selected equipment, fixed category, trimmed nonblank description.
        throw new FeatureNotImplementedException("MaintenanceRequest.validateRequiredFields");
    }
    public static Boolean validatePhoto(String photoPath) {
        // TODO BR04: optional; extension + readable + decodable JPEG/PNG, case-insensitive.
        throw new FeatureNotImplementedException("MaintenanceRequest.validatePhoto");
    }
    public static Boolean checkDuplicateRequest(Equipment equipment) {
        // TODO BR05: same equipmentId AND one of RepairStatuses.OPEN.
        throw new FeatureNotImplementedException("MaintenanceRequest.checkDuplicateRequest");
    }
    public static List<Map<String, Object>> getOpenRequestSummaries(Equipment equipment) {
        // TODO BR06: approval required; only issueCategory:String, repairStatus:String, count:Integer.
        // Do not send other students' MaintenanceRequest objects to student UI.
        throw new FeatureNotImplementedException("MaintenanceRequest.getOpenRequestSummaries");
    }
    public MaintenanceRequest createRequest() {
        // TODO BR08/10: only after final validation; ID/date/status -> save -> notify all once.
        throw new FeatureNotImplementedException("MaintenanceRequest.createRequest");
    }
    public String generateRequestId() {
        // TODO BR08: assign a unique ID against the same shared store (including seeded IDs).
        throw new FeatureNotImplementedException("MaintenanceRequest.generateRequestId");
    }
    public void initializeStatus() {
        // TODO BR08: initialize formal request as PENDING_REVIEW, never a draft status.
        throw new FeatureNotImplementedException("MaintenanceRequest.initializeStatus");
    }
    public void notifyAdministrator() {
        // TODO BR10: only after save; call every Administrator.receiveNotification exactly once.
        throw new FeatureNotImplementedException("MaintenanceRequest.notifyAdministrator");
    }
    public String getRequestId() { return requestId; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public String getRepairStatus() { return repairStatus; }

    /** Implementation supplements: UI read-only binding and association access. */
    public String getIssueCategory() { return issueCategory; }
    public String getDescription() { return description; }
    public String getContactInfo() { return contactInfo; }
    public String getPhotoPath() { return photoPath; }
    public Student getStudent() { return student; }
    public Equipment getEquipment() { return equipment; }
}
