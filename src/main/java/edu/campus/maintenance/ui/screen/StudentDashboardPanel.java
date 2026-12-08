package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import javax.swing.*;

public final class StudentDashboardPanel extends JPanel {
    private final JLabel identity = new JLabel();
    public StudentDashboardPanel(Runnable begin, Runnable logout) {
        super(new BorderLayout()); JPanel page = UiSupport.page("Student Dashboard");
        JPanel body = new JPanel(new GridLayout(0, 1, 8, 8));
        body.add(identity); body.add(new JLabel("UC01 Submit Maintenance Request — development skeleton"));
        body.add(new JLabel("UC02 / UC04–06 are outside this skeleton's implementation scope."));
        page.add(UiSupport.buttons(UiSupport.button("Log Out", logout),
                UiSupport.button("Submit Maintenance Request", begin)), BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER); add(page);
    }
    public void bind(Student student) { identity.setText(student.getName() + " / " + student.getStudentId()); }
}
