package edu.campus.maintenance.business;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.support.FeatureNotImplementedException;
import java.util.List;
import java.util.Map;

/**
 * Implementation-layer query helper (P00 G02 contract; not a Domain Class).
 * Owned by Member C (P05). MaintenanceRequest delegates duplicate and summary queries here.
 */
public final class DuplicateQueries {
    private DuplicateQueries() { }

    public static Boolean hasOpenRequest(Equipment equipment) {
        // TODO P05 (BR05): check same equipmentId AND RepairStatuses.OPEN in MemoryStore.shared().requests().
        throw new FeatureNotImplementedException("DuplicateQueries.hasOpenRequest");
    }

    public static List<Map<String, Object>> getOpenRequestSummaries(Equipment equipment) {
        // TODO P05 (BR06): grouped summary maps with keys issueCategory:String, repairStatus:String, count:Integer.
        throw new FeatureNotImplementedException("DuplicateQueries.getOpenRequestSummaries");
    }
}
