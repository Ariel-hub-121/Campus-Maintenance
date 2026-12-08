package edu.campus.maintenance.demo;

import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import java.time.LocalDateTime;
import java.util.List;

/** Fictional D0 fixtures from the Demo specification, chapter 5. */
public final class DemoData {
    private DemoData() { }
    public static void reset() {
        Student s1 = new Student("U-S001", "student01", "DemoS01!", "林示範", "0900-000-101", "S001");
        Student s2 = new Student("U-S002", "student02", "DemoS02!", "陳測試", "0900-000-102", "S002");
        Administrator a1 = new Administrator("U-A001", "admin01", "DemoA01!", "王管理", "0900-000-201", "A001");
        Administrator a2 = new Administrator("U-A002", "admin02", "DemoA02!", "李管理", "0900-000-202", "A002");
        List<Equipment> eq = List.of(
                new Equipment("EQ-A101-P01", "教學投影機", "PROJECTOR", "A101"),
                new Equipment("EQ-A101-AC01", "分離式冷氣", "AIR_CONDITIONER", "A101"),
                new Equipment("EQ-A102-L01", "前排照明燈", "LIGHT", "A102"),
                new Equipment("EQ-A102-D01", "學生課桌", "DESK", "A102"),
                new Equipment("EQ-B201-N01", "無線網路基地台", "ACCESS_POINT", "B201"),
                new Equipment("EQ-B201-P01", "教學投影機", "PROJECTOR", "B201"));
        List<MaintenanceRequest> requests = List.of(
                fixture(1, s2, eq.get(1), "AIR_CONDITIONING", "冷氣無冷風。", 0, "PENDING_REVIEW"),
                fixture(2, s2, eq.get(1), "AIR_CONDITIONING", "冷氣異音。", 10, "APPROVED"),
                fixture(3, s2, eq.get(1), "ELECTRICAL", "電源接觸異常。", 20, "PENDING"),
                fixture(4, s2, eq.get(1), "AIR_CONDITIONING", "運轉後漏水。", 30, "IN_PROGRESS"),
                fixture(5, s2, eq.get(2), "LIGHTING", "照明不亮，既已修復。", 40, "COMPLETED"),
                fixture(6, s2, eq.get(2), "LIGHTING", "非故障誤報。", 50, "REJECTED"),
                fixture(7, s2, eq.get(4), "NETWORK", "無線網路斷線。", 60, "PENDING_REVIEW"));
        MemoryStore.shared().loadDemoData(List.of(s1, s2, a1, a2), eq, requests);
    }
    private static MaintenanceRequest fixture(int id, Student student, Equipment equipment,
            String category, String description, int minute, String status) {
        return MaintenanceRequest.demoFixture("MR-DEMO-%03d".formatted(id), student, equipment,
                category, description, LocalDateTime.of(2026, 12, 8, 9, 0).plusMinutes(minute), status);
    }
}
