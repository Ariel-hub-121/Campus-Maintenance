package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Reusable read-only UI component, not a domain class. */
public abstract class RequestTablePanel extends JPanel {
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Request ID", "Request Date", "Equipment", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JLabel message = new JLabel();
    protected RequestTablePanel(String title, Runnable refresh, Runnable back) {
        super(new BorderLayout()); JPanel page = UiSupport.page(title);
        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.add(message, BorderLayout.NORTH); body.add(new JScrollPane(new JTable(rows)));
        page.add(body); page.add(UiSupport.buttons(UiSupport.button("Back to Dashboard", back),
                UiSupport.button("Refresh", refresh)), BorderLayout.SOUTH); add(page);
    }
    protected void bind(List<MaintenanceRequest> requests, String description) {
        rows.setRowCount(0);
        for (MaintenanceRequest request : requests) rows.addRow(new Object[]{request.getRequestId(),
                request.getRequestDate(),
                request.getEquipment() == null ? "" : request.getEquipment().getEquipmentId(),
                request.getRepairStatus()});
        message.setText(description + " — " + requests.size() + " record(s)");
    }
}
