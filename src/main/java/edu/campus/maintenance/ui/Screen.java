package edu.campus.maintenance.ui;

/** UI navigation only; this enum is NOT IssueCategory or RepairStatus. */
public enum Screen {
    LOGIN("Login"), STUDENT_DASHBOARD("Student Dashboard"),
    EQUIPMENT("Select Location and Equipment"), DETAILS("Provide Issue Details"),
    REVIEW("Review and Confirm Submission"), RECEIPT("Submission Receipt"),
    ADMIN_DASHBOARD("Administrator Dashboard"), NOTIFICATIONS("Notification List"),
    PENDING("Pending Request List");
    private final String label;
    Screen(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
