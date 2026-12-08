package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import javax.swing.*;

public final class ReceiptStepPanel extends JPanel {
    private final JTextArea receipt = new JTextArea();
    public ReceiptStepPanel(Runnable dashboard) {
        super(new BorderLayout()); JPanel page = UiSupport.page("Step 4: Submission Receipt");
        receipt.setEditable(false); page.add(new JScrollPane(receipt));
        page.add(UiSupport.buttons(UiSupport.button("Return to Dashboard", dashboard)), BorderLayout.SOUTH);
        add(page); bind(null);
    }
    public void bind(MaintenanceRequest request) {
        if (request == null || request.getRequestId() == null) {
            receipt.setText("NOT SUBMITTED — layout preview only\n\nRequest ID: —\nRequest Date: —"
                    + "\nEquipment: —\nStatus: —\nNotification Result: not sent"
                    + "\n\nTODO: connect only an actually saved request; never display fake success.");
        } else {
            receipt.setText("Saved Request ID: " + request.getRequestId()
                    + "\nRequest Date: " + request.getRequestDate()
                    + "\nEquipment: " + request.getEquipment()
                    + "\nStatus: " + request.getRepairStatus()
                    + "\nNotification Result: TODO — actual execution result must be supplied.");
        }
    }
}
