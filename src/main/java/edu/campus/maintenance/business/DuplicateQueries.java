package edu.campus.maintenance.business;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.FeatureNotImplementedException;
import edu.campus.maintenance.support.RepairStatuses;
import java.util.List;
import java.util.Map;

/**
 * Implementation-layer query helper (P00 G02 contract; not a Domain Class).
 * Owned by Member C (P05). MaintenanceRequest delegates duplicate and summary queries here.
 */
public final class DuplicateQueries {
    private DuplicateQueries() { }

    public static Boolean hasOpenRequest(Equipment equipment) {
        if (equipment == null) return false;

        String equipmentId = equipment.getEquipmentId();
        for (var request : MemoryStore.shared().requests()) {
            Equipment existingEquipment = request.getEquipment();
            String status = request.getRepairStatus();
            if (existingEquipment != null && equipmentId.equals(existingEquipment.getEquipmentId())
                    && status != null && RepairStatuses.OPEN.contains(status)) {
                return true;
            }
        }
        return false;
    }

    public static List<Map<String, Object>> getOpenRequestSummaries(Equipment equipment) {
        // TODO P05 (BR06): grouped summary maps with keys issueCategory:String, repairStatus:String, count:Integer.
        throw new FeatureNotImplementedException("DuplicateQueries.getOpenRequestSummaries");
    }
}
