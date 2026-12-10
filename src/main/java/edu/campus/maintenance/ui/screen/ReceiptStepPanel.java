package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.application.RequestFlow;
import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public final class ReceiptStepPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
    private final RequestFlow flow = new RequestFlow();
    private final JTextArea receipt = new JTextArea();

    public ReceiptStepPanel(Runnable dashboard) {
        super(new BorderLayout());
        JPanel page = UiSupport.page("Step 4: Submission Receipt");
        receipt.setEditable(false);
        page.add(new JScrollPane(receipt));
        page.add(UiSupport.buttons(UiSupport.button("Return to Dashboard", dashboard)), BorderLayout.SOUTH);
        add(page);
        bind(null);
    }

    public void bind(MaintenanceRequest request) {
        if (request == null || request.getRequestId() == null) {
            receipt.setText("NOT SUBMITTED");
            return;
        }

        Map<String, Boolean> results = flow.actualNotificationResults(request);
        long delivered = results.values().stream().filter(Boolean.TRUE::equals).count();
        String notificationResult = results.isEmpty()
                ? "No administrator delivery results available."
                : "Delivered to %d of %d administrators.".formatted(delivered, results.size());

        receipt.setText("""
                Saved Request ID: %s
                Request Date: %s
                Equipment: %s
                Location: %s
                Status: %s
                Notification Result: %s
                """.formatted(request.getRequestId(), DATE_FORMAT.format(request.getRequestDate()),
                request.getEquipment(), request.getEquipment().getLocation(), request.getRepairStatus(),
                notificationResult));
        receipt.setCaretPosition(0);
    }
}
