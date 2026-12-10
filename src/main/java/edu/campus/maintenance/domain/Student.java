package edu.campus.maintenance.domain;

public final class Student extends User {
    private final String studentId;

    /** Implementation supplement. */
    public Student(String userId, String username, String password, String name,
                   String phone, String studentId) {
        super(userId, username, password, name, phone);
        this.studentId = java.util.Objects.requireNonNull(studentId);
    }

    public String getStudentId() { return studentId; }

    public MaintenanceRequest submitRequest(Equipment equipment, String category, String description,
            String contactInfo, String photoPath, Boolean allowDuplicate) {
        MaintenanceRequest candidate = new MaintenanceRequest(this, equipment, category, description,
                contactInfo == null ? "" : contactInfo, photoPath == null ? "" : photoPath);
        if (!Boolean.TRUE.equals(candidate.validateRequiredFields())) {
            return null;
        }
        if (!Boolean.TRUE.equals(MaintenanceRequest.validatePhoto(candidate.getPhotoPath()))) {
            return null;
        }
        if (Boolean.TRUE.equals(MaintenanceRequest.checkDuplicateRequest(equipment))
                && !Boolean.TRUE.equals(allowDuplicate)) {
            return null;
        }
        return candidate.createRequest();
    }

    public void cancelDraft() {
        // Domain-side cancellation hook (P00 G04): Student holds no Swing components and persists no draft.
        // UI RequestDraft disposal is coordinated by RequestFlow.cancel(Student, RequestDraft).
    }
}
