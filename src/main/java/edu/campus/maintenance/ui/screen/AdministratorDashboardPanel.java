package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Administrator;
import java.awt.*;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class AdministratorDashboardPanel extends JPanel {
    private final JLabel identity = new JLabel();
    public AdministratorDashboardPanel(Runnable notifications, Runnable pending, Runnable logout) {
        super(new BorderLayout(0, 14));
        setBackground(PAPER);
        add(header("Administrator Dashboard"), BorderLayout.NORTH);

        JPanel actions = actionRow(actionButton("View Notifications", notifications, false),
                actionButton("View Pending Requests", pending, true));
        add(topAligned(content(accountSummary(identity), section("Request Management", actions))),
                BorderLayout.CENTER);
        add(footer(actionButton("Log Out", logout, false)), BorderLayout.SOUTH);
    }
    public void bind(Administrator admin) { identity.setText(admin.getName() + " / " + admin.getAdminId()); }
}
