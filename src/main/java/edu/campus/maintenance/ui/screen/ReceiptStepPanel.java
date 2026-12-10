package edu.campus.maintenance.ui.screen;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

import edu.campus.maintenance.application.RequestFlow;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.MaintenanceRequest;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public final class ReceiptStepPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
    private final RequestFlow flow = new RequestFlow();
    private final JTextArea receipt = new JTextArea();

    public ReceiptStepPanel(Runnable dashboard) {
        super(new BorderLayout(0, 10));
        setBackground(PAPER);
        add(stepHeading("Submission Receipt"), BorderLayout.NORTH);
        receipt.setEditable(false);
        add(content(section("Request Summary", paperText(receipt))), BorderLayout.CENTER);
        add(footer(actionButton("Return to Dashboard", dashboard, true)), BorderLayout.SOUTH);
        bind(null);
    }

    public void bind(MaintenanceRequest request) {
        if (request == null || request.getRequestId() == null || request.getRequestId().isBlank()) {
            bind(request, Map.of());
            return;
        }
        bind(request, flow.actualNotificationResults(request));
    }

    /** P00 G06 overload: renders the saved request together with verified per-administrator delivery results. */
    public void bind(MaintenanceRequest request, Map<String, Boolean> notificationResults) {
        if (request == null || request.getRequestId() == null || request.getRequestId().isBlank()) {
            receipt.setText("NOT SUBMITTED");
            receipt.setCaretPosition(0);
            return;
        }

        Map<String, Boolean> results = notificationResults == null ? Map.of() : notificationResults;
        long delivered = results.values().stream().filter(Boolean.TRUE::equals).count();
        String notificationResult;
        if (results.isEmpty()) {
            notificationResult = "No administrator delivery results available.";
        } else {
            String details = results.entrySet().stream()
                    .map(entry -> entry.getKey() + ": " + (Boolean.TRUE.equals(entry.getValue()) ? "received" : "not received"))
                    .collect(Collectors.joining(", "));
            notificationResult = "Delivered to %d of %d administrators (%s).".formatted(delivered, results.size(), details);
        }

        String requestDate = request.getRequestDate() == null ? "—" : DATE_FORMAT.format(request.getRequestDate());
        Equipment equipment = request.getEquipment();
        String equipmentLabel = equipment == null ? "—" : equipment.toString();
        String location = equipment == null ? "—" : equipment.getLocation();
        String status = request.getRepairStatus() == null || request.getRepairStatus().isBlank()
                ? "—" : request.getRepairStatus();

        receipt.setText("""
                Saved Request ID: %s
                Request Date: %s
                Equipment: %s
                Location: %s
                Status: %s
                Notification Result: %s
                """.formatted(request.getRequestId(), requestDate, equipmentLabel, location, status, notificationResult));
        receipt.setCaretPosition(0);
    }
}
