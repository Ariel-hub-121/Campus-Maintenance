package edu.campus.maintenance.test;

import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.IssueCategories;
import edu.campus.maintenance.support.RepairStatuses;
import edu.campus.maintenance.ui.screen.PendingRequestListPanel;
import edu.campus.maintenance.ui.screen.ReceiptStepPanel;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Member E (P09/P10): verifies ReceiptStepPanel display (NOT SUBMITTED, null safety, saved request,
 * G06 per-administrator delivery results) and PendingRequestListPanel D0/post-creation/refresh display.
 */
public final class ReceiptPendingViewTest {
    private ReceiptPendingViewTest() { }

    public static void main(String[] args) throws Exception {
        run();
        System.out.println("PASS ReceiptPendingViewTest assertions=" + Checks.assertions);
    }

    static void run() throws Exception {
        onEdt(ReceiptPendingViewTest::verifyReceiptAndPendingPanels);
    }

    private static void verifyReceiptAndPendingPanels() {
        DemoData.reset();
        MemoryStore store = MemoryStore.shared();
        Student student = store.users().stream().filter(Student.class::isInstance)
                .map(Student.class::cast).findFirst().orElseThrow();
        Administrator admin = store.users().stream().filter(Administrator.class::isInstance)
                .map(Administrator.class::cast).findFirst().orElseThrow();
        Equipment equipment = store.equipment().getFirst();

        ReceiptStepPanel receiptPanel = new ReceiptStepPanel(() -> { });
        JTextArea area = first(receiptPanel, JTextArea.class);

        // 1. Null and unsaved candidates stay NOT SUBMITTED
        Checks.check("NOT SUBMITTED".equals(area.getText()), "initial receipt shows NOT SUBMITTED");
        MaintenanceRequest unsaved = new MaintenanceRequest(student, equipment, IssueCategories.ELECTRICAL, "測試", "", "");
        receiptPanel.bind(unsaved);
        Checks.check("NOT SUBMITTED".equals(area.getText()), "candidate without ID shows NOT SUBMITTED");

        // 2. Partial request (ID set, null date/equipment/status) does not crash with NPE
        MaintenanceRequest partial = new MaintenanceRequest(student, null, IssueCategories.OTHER, "測試", "", "");
        partial.generateRequestId();
        receiptPanel.bind(partial);
        String partialText = area.getText();
        Checks.check(partialText.contains(partial.getRequestId())
                && partialText.contains("Request Date: —")
                && partialText.contains("Equipment: —")
                && partialText.contains("Location: —")
                && partialText.contains("Status: —"),
                "partial request safely displays em-dash fallbacks without NPE");

        // 3. Real saved request shows ID, formatted date, equipment, location, status, and per-admin delivery
        PendingRequestListPanel pendingPanel = new PendingRequestListPanel(() -> { }, () -> { });
        JTable pendingTable = first(pendingPanel, JTable.class);
        pendingPanel.bind(admin);
        Checks.check(pendingTable.getRowCount() == 2, "P10 D0 pending list displays 2 rows");
        pendingPanel.bind(admin);
        Checks.check(pendingTable.getRowCount() == 2, "P10 repeated refresh does not accumulate rows");

        try {
            MaintenanceRequest saved = new MaintenanceRequest(
                    student, equipment, IssueCategories.ELECTRICAL, "投影機無法啟動。", "", "").createRequest();
            Checks.check(saved != null && store.containsRequest(saved), "saved request created for receipt test");

            receiptPanel.bind(saved);
            String savedText = area.getText();
            Checks.check(savedText.contains("Saved Request ID: " + saved.getRequestId()), "receipt shows saved ID");
            Checks.check(savedText.contains("Equipment: " + equipment), "receipt shows equipment");
            Checks.check(savedText.contains("Location: " + equipment.getLocation()), "receipt shows location");
            Checks.check(savedText.contains("Status: " + RepairStatuses.PENDING_REVIEW), "receipt shows PENDING_REVIEW");
            Checks.check(savedText.contains("Delivered to 2 of 2 administrators (A001: received, A002: received)."),
                    "receipt shows actual per-administrator delivery details");

            // 4. G06 overload accurately reports partial delivery and empty delivery maps
            Map<String, Boolean> partialDelivery = new LinkedHashMap<>();
            partialDelivery.put("A001", true);
            partialDelivery.put("A002", false);
            receiptPanel.bind(saved, partialDelivery);
            Checks.check(area.getText().contains("Delivered to 1 of 2 administrators (A001: received, A002: not received)."),
                    "G06 overload reports partial administrator delivery truthfully");

            receiptPanel.bind(saved, Map.of());
            Checks.check(area.getText().contains("No administrator delivery results available."),
                    "G06 overload handles empty delivery map gracefully");

            // 5. Pending list dynamically grows 2 -> 3 and refresh stays at 3
            pendingPanel.bind(admin);
            Checks.check(pendingTable.getRowCount() == 3, "P10 pending list grows 2 -> 3 after saved request");
            pendingPanel.bind(admin);
            Checks.check(pendingTable.getRowCount() == 3, "P10 refresh after new request does not duplicate rows");

            // 6. Resetting receipt with null clears back to NOT SUBMITTED
            receiptPanel.bind(null);
            Checks.check("NOT SUBMITTED".equals(area.getText()), "bind(null) resets receipt to NOT SUBMITTED");
        } finally {
            DemoData.reset();
        }
    }

    private static void onEdt(Runnable body) throws Exception {
        try {
            SwingUtilities.invokeAndWait(body);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Error error) throw error;
            if (ex.getCause() instanceof RuntimeException runtime) throw runtime;
            throw ex;
        }
    }

    private static <T extends Component> T first(Container root, Class<T> type) {
        for (Component component : descendants(root)) {
            if (type.isInstance(component)) return type.cast(component);
        }
        throw new IllegalStateException("Component not found: " + type.getSimpleName());
    }

    private static List<Component> descendants(Container root) {
        List<Component> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            result.add(child);
            if (child instanceof Container container) result.addAll(descendants(container));
        }
        return result;
    }
}
