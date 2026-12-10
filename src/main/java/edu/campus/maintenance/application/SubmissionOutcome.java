package edu.campus.maintenance.application;

import edu.campus.maintenance.domain.MaintenanceRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Implementation-layer submission result (P00 G05/G06 contract; not a Domain Class).
 * Reports exact failure reason and verified administrator notification outcomes without changing Domain signatures.
 */
public final class SubmissionOutcome {
    public enum Status {
        CREATED,
        MISSING_REQUIRED_FIELDS,
        INVALID_PHOTO,
        UNCONFIRMED_DUPLICATE,
        REJECTED
    }

    private final Status status;
    private final MaintenanceRequest request;
    private final Map<String, Boolean> notificationResults;
    private final String message;

    private SubmissionOutcome(Status status, MaintenanceRequest request,
                              Map<String, Boolean> notificationResults, String message) {
        this.status = Objects.requireNonNull(status);
        this.request = request;
        this.notificationResults = Collections.unmodifiableMap(new LinkedHashMap<>(notificationResults));
        this.message = message == null ? "" : message;
    }

    public static SubmissionOutcome created(MaintenanceRequest request, Map<String, Boolean> notificationResults) {
        return new SubmissionOutcome(Status.CREATED, Objects.requireNonNull(request),
                notificationResults == null ? Map.of() : notificationResults, "Request created.");
    }

    public static SubmissionOutcome failure(Status status, String message) {
        if (status == Status.CREATED) {
            throw new IllegalArgumentException("Use created(...) for CREATED outcome");
        }
        return new SubmissionOutcome(status, null, Map.of(), message);
    }

    public Status status() { return status; }
    public boolean isCreated() { return status == Status.CREATED && request != null; }
    public MaintenanceRequest request() { return request; }
    public Map<String, Boolean> notificationResults() { return notificationResults; }
    public String message() { return message; }
}
