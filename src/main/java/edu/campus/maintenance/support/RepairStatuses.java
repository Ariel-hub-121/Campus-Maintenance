package edu.campus.maintenance.support;

import java.util.List;
import java.util.Set;

/** Implementation constants only. Domain repairStatus remains String. */
public final class RepairStatuses {
    public static final String PENDING_REVIEW = "PENDING_REVIEW";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String PENDING = "PENDING";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";
    public static final List<String> VALUES = List.of(
            PENDING_REVIEW, APPROVED, REJECTED, PENDING, IN_PROGRESS, COMPLETED);
    public static final Set<String> OPEN = Set.of(PENDING_REVIEW, APPROVED, PENDING, IN_PROGRESS);
    private RepairStatuses() { }
}
