package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.ui.Screen;
import java.awt.*;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class ReceiptStepPanel extends JPanel {
    private final JTextArea receipt = new JTextArea();
    public ReceiptStepPanel(Runnable dashboard) {
        super(new BorderLayout(0, 10));
        setBackground(PAPER);
        add(header(Screen.RECEIPT, "Submission Receipt"), BorderLayout.NORTH);
        receipt.setEditable(false);
        add(content(section("Request Summary", paperText(receipt))), BorderLayout.CENTER);
        add(footer(actionButton("Return to Dashboard", dashboard, true)), BorderLayout.SOUTH);
        bind(null);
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
