package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Administrator;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import javax.swing.*;

public final class AdministratorDashboardPanel extends JPanel {
    private final JLabel identity = new JLabel();
    public AdministratorDashboardPanel(Runnable notifications, Runnable pending, Runnable logout) {
        super(new BorderLayout()); JPanel page = UiSupport.page("Administrator Dashboard");
        page.add(identity);
        page.add(UiSupport.buttons(UiSupport.button("Log Out", logout),
                UiSupport.button("View Notifications", notifications),
                UiSupport.button("View Pending Requests", pending)), BorderLayout.SOUTH); add(page);
    }
    public void bind(Administrator admin) { identity.setText(admin.getName() + " / " + admin.getAdminId()); }
}
