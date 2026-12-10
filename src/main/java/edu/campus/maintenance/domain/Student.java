package edu.campus.maintenance.domain;

import edu.campus.maintenance.support.FeatureNotImplementedException;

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
        // TODO UC01 S-3/S-4: final validation, duplicate consent, then delegate creation.
        // Completed implementation: invalid input => null and zero persistence/notifications.
        throw new FeatureNotImplementedException("Student.submitRequest");
    }

    /** Cancelling leaves the student account intact. RequestFlow clears the session's UI draft. */
    public void cancelDraft() { }
}
