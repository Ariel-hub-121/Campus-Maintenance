package edu.campus.maintenance.domain;

import edu.campus.maintenance.infrastructure.MemoryStore;
import java.util.List;
import java.util.Objects;

public final class Equipment {
    private final String equipmentId;
    private final String equipmentName;
    private final String equipmentType;
    private final String location;

    /** Implementation supplement; there is no UI action for adding equipment. */
    public Equipment(String equipmentId, String equipmentName, String equipmentType, String location) {
        this.equipmentId = Objects.requireNonNull(equipmentId);
        this.equipmentName = Objects.requireNonNull(equipmentName);
        this.equipmentType = Objects.requireNonNull(equipmentType);
        this.location = Objects.requireNonNull(location);
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    /**
     * Fixed catalog only: items of exactly this location; unknown or null location
     * gives an empty, read-only list.
     */
    public static List<Equipment> queryEquipment(String location) {
        if (location == null)
            return List.of();
        return MemoryStore.shared().equipment().stream()
                .filter(e -> e.location.equals(location)).toList();
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public String getLocation() {
        return location;
    }

    /** Implementation supplement: Swing JComboBox label. */
    @Override
    public String toString() {
        return equipmentId + " — " + equipmentName;
    }
}
