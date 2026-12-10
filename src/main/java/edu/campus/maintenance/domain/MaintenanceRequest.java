package edu.campus.maintenance.domain;

import edu.campus.maintenance.business.DuplicateQueries;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.DetailsRules;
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
        if (!DetailsRules.validateRequiredFields(equipment, issueCategory, description)) {
            return false;
        }
        return MemoryStore.shared().equipment().stream()
                .anyMatch(item -> item.getEquipmentId().equals(equipment.getEquipmentId()));
    }

    public static Boolean validatePhoto(String photoPath) {
        return DetailsRules.validatePhoto(photoPath);
    }

    public static Boolean checkDuplicateRequest(Equipment equipment) {
        return DuplicateQueries.hasOpenRequest(equipment);
    }

    public static List<Map<String, Object>> getOpenRequestSummaries(Equipment equipment) {
        return DuplicateQueries.getOpenRequestSummaries(equipment);
    }

    public MaintenanceRequest createRequest() {
        MemoryStore store = MemoryStore.shared();
        if (store.containsRequest(this)) {
            throw new IllegalStateException("MaintenanceRequest is already persisted: " + requestId);
        }
        if (!Boolean.TRUE.equals(validateRequiredFields()) || !Boolean.TRUE.equals(validatePhoto(photoPath))) {
            return null;
        }
        synchronized (store) {
            if (store.containsRequest(this)) {
                throw new IllegalStateException("MaintenanceRequest is already persisted: " + requestId);
            }
            String previousId = this.requestId;
            LocalDateTime previousDate = this.requestDate;
            String previousStatus = this.repairStatus;
            try {
                generateRequestId();
                this.requestDate = LocalDateTime.now();
                initializeStatus();
                store.saveNew(this);
            } catch (RuntimeException ex) {
                this.requestId = previousId;
                this.requestDate = previousDate;
                this.repairStatus = previousStatus;
                throw ex;
            }
        }
        notifyAdministrator();
        return this;
    }

    public String generateRequestId() {
        MemoryStore store = MemoryStore.shared();
        if (this.requestId != null && !this.requestId.isBlank() && store.containsRequest(this)) {
            return this.requestId;
        }
        this.requestId = store.allocateRequestId();
        return this.requestId;
    }

    public void initializeStatus() {
        this.repairStatus = RepairStatuses.PENDING_REVIEW;
    }

    public void notifyAdministrator() {
        MemoryStore store = MemoryStore.shared();
        if (this.requestId == null || !store.containsRequest(this)) {
            throw new IllegalStateException("Cannot notify administrators before formal persistence");
        }
        for (User user : store.users()) {
            if (user instanceof Administrator admin) {
                admin.receiveNotification(this);
            }
        }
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
