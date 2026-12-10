package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.ui.Screen;
import edu.campus.maintenance.ui.UiSupport;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class ReviewStepPanel extends JPanel {
    private final JTextArea reporter = valueField();
    private final JTextArea equipmentName = valueField();
    private final JTextArea type = valueField();
    private final JTextArea location = valueField();
    private final JTextArea category = valueField();
    private final JTextArea description = valueField();
    private final JTextArea contact = valueField();
    private final JTextArea photoPath = valueField();
    private final JTextArea consent = valueField();
    private final PhotoPreviewLabel photoPreview = new PhotoPreviewLabel();

    public ReviewStepPanel(Runnable editEquipment, Runnable editDetails, Runnable confirm, Runnable cancel) {
        super(new BorderLayout(0, 10));
        setBackground(PAPER);

        JPanel header = header(Screen.REVIEW, "Review Request");
        JLabel notice = new JLabel("SKELETON PREVIEW — no validation or submission success is implied.");
        notice.setForeground(MUTED);
        notice.setBorder(BorderFactory.createEmptyBorder(4, 24, 0, 24));
        notice.setAlignmentX(LEFT_ALIGNMENT);
        header.add(notice);
        add(header, BorderLayout.NORTH);

        DetailRows rows = new DetailRows();
        rows.addField("Reporter", reporter);
        rows.addField("Equipment", equipmentName);
        rows.addField("Type", type);
        rows.addField("Location", location);
        rows.addField("Category", category);
        rows.addField("Description", description);
        rows.addField("Contact Info", contact);
        rows.addField("Photo Path", photoPath);
        rows.addField("Duplicate consent", consent);
        JScrollPane summary = new JScrollPane(rows,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        summary.setBorder(BorderFactory.createEmptyBorder());
        summary.getViewport().setBackground(PAPER);

        add(content(section("Request Details", summary),
                section("Photo Preview", photoFrame(photoPreview))), BorderLayout.CENTER);

        JPanel footer = footer(actionButton("Confirm Submission (TODO)", confirm, true),
                actionButton("Edit Equipment", editEquipment, false),
                actionButton("Edit Details", editDetails, false),
                actionButton("Cancel", cancel, false));
        JLabel integrationNote = new JLabel("TODO: final revalidation / creation integration.");
        integrationNote.setForeground(MUTED);
        footer.add(integrationNote, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void bind(Student student, RequestDraft draft) {
        var equipment = draft.equipment();
        photoPreview.bind(draft.photoPath());
        reporter.setText(student.getName() + " / " + student.getStudentId());
        equipmentName.setText(equipment == null ? "(not selected)" : equipment.toString());
        type.setText(equipment == null ? "—" : equipment.getEquipmentType());
        location.setText(equipment == null ? "—" : equipment.getLocation());
        category.setText(UiSupport.provided(draft.category()));
        description.setText(UiSupport.provided(draft.description()));
        contact.setText(UiSupport.provided(draft.contactInfo()));
        photoPath.setText(UiSupport.provided(draft.photoPath()));
        consent.setText(draft.allowDuplicate().toString());
    }

    private static JTextArea valueField() {
        JTextArea field = new JTextArea();
        field.setEditable(false);
        field.setLineWrap(true);
        field.setWrapStyleWord(true);
        field.setOpaque(false);
        field.setFont(field.getFont().deriveFont(Font.PLAIN, 14f));
        field.setForeground(INK);
        return field;
    }

    private static final class DetailRows extends JPanel implements Scrollable {
        private DetailRows() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(PAPER);
        }

        private void addField(String name, JTextArea value) {
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, RULE),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            JLabel label = new JLabel(name);
            label.setForeground(INK);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
            label.setPreferredSize(new Dimension(132, label.getPreferredSize().height));
            label.setVerticalAlignment(SwingConstants.TOP);
            label.setLabelFor(value);
            row.add(label, BorderLayout.WEST);
            row.add(value, BorderLayout.CENTER);
            add(row);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(24, visible.height - 24);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
