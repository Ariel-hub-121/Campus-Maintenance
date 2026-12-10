package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Student;
import java.awt.*;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class StudentDashboardPanel extends JPanel {
    private final JLabel identity = new JLabel();
    public StudentDashboardPanel(Runnable begin, Runnable logout) {
        super(new BorderLayout(0, 14));
        setBackground(PAPER);
        add(header("Student Dashboard"), BorderLayout.NORTH);
        JLabel scope = new JLabel("<html>Submit a campus equipment maintenance request (UC01).<br>"
                + "Personal request tracking (UC02) and review/assignment workflows (UC04–06) are outside this Demo scope.</html>");
        scope.setForeground(MUTED);
        scope.setFont(scope.getFont().deriveFont(Font.PLAIN, 14f));
        scope.setVerticalAlignment(SwingConstants.TOP);
        scope.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel requests = new JPanel(new BorderLayout());
        requests.setOpaque(false);
        requests.add(scope, BorderLayout.NORTH);
        requests.add(actionRow(actionButton("Submit Maintenance Request", begin, true)), BorderLayout.SOUTH);
        add(topAligned(content(accountSummary(identity), section("Maintenance Requests", requests))),
                BorderLayout.CENTER);
        add(footer(actionButton("Log Out", logout, false)), BorderLayout.SOUTH);
    }
    public void bind(Student student) { identity.setText(student.getName() + " / " + student.getStudentId()); }
}
