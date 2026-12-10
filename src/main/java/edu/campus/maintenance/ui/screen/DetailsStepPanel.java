package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.application.RequestFlow;
import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.support.*;
import edu.campus.maintenance.ui.UiSupport;
import edu.campus.maintenance.ui.dialog.InvalidPhotoDialog;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class DetailsStepPanel extends JPanel {
    private final RequestDraft draft;
    private final RequestFlow flow;
    private final JTextField name = new JTextField();
    private final JTextField studentId = new JTextField();
    private final JComboBox<String> category = new JComboBox<>();
    private final JTextArea description = new JTextArea(4, 30);
    private final JTextField contact = new JTextField();
    private final JTextField photo = new JTextField();
    private final JLabel preview = new JLabel("No photo selected");
    public DetailsStepPanel(RequestDraft draft, RequestFlow flow, Runnable back, Runnable next, Runnable cancel) {
        super(new BorderLayout()); this.draft = draft; this.flow = flow;
        JPanel page = UiSupport.page("Step 2: Provide Issue Details");
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 10));
        name.setEditable(false); studentId.setEditable(false); photo.setEditable(false);
        category.addItem(""); IssueCategories.VALUES.forEach(category::addItem);
        fields.add(new JLabel("Name (read-only)")); fields.add(name);
        fields.add(new JLabel("Student ID (read-only)")); fields.add(studentId);
        fields.add(new JLabel("Issue Category *")); fields.add(category);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        fields.add(new JLabel("Description *")); fields.add(new JScrollPane(description));
        fields.add(new JLabel("Contact Info (optional)")); fields.add(contact);
        fields.add(new JLabel("Photo Path (optional)")); fields.add(photo);
        fields.add(UiSupport.buttons(UiSupport.button("Choose Photo", this::choosePhoto),
                UiSupport.button("Remove Photo", () -> { photo.setText(""); preview.setIcon(null);
                    preview.setText("No photo selected"); save(); })));
        fields.add(preview);
        page.add(new JScrollPane(fields));
        page.add(UiSupport.buttons(UiSupport.button("Back", () -> { save(); back.run(); }),
                UiSupport.button("Cancel", () -> { save(); cancel.run(); }),
                UiSupport.button("Validate and Next", () -> { save(); next.run(); })), BorderLayout.SOUTH);
        add(page);
    }
    public void bind(Student student) {
        name.setText(student.getName()); studentId.setText(student.getStudentId());
        category.setSelectedItem(draft.category()); description.setText(draft.description());
        contact.setText(draft.contactInfo()); photo.setText(draft.photoPath());
        preview.setIcon(null);
        preview.setText("No photo selected");

        if (!draft.photoPath().isBlank()) {
            java.io.File file = new java.io.File(draft.photoPath());
            if (!showPhotoPreview(file)) {
                preview.setText("Photo unavailable");
            }
        }
    }
    public void save() {
        draft.setDetails((String) category.getSelectedItem(), description.getText(), contact.getText(), photo.getText());
    }
    private void choosePhoto() {
        save();

        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = chooser.getSelectedFile();
        String path = file.getAbsolutePath();

        if (!DetailsRules.validatePhoto(path) || !showPhotoPreview(file)) {
            InvalidPhotoDialog.show(this);
            return;
        }

        photo.setText(path);
        save();
    }

    private boolean showPhotoPreview(java.io.File file) {
        try {
            var image = ImageIO.read(file);
            if (image == null) {
                return false;
            }

            // 保留長寬比，避免直拍的照片被壓扁。
            double scale = Math.min(150.0 / image.getWidth(), 95.0 / image.getHeight());
            scale = Math.min(scale, 1.0);
            int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(image.getHeight() * scale));

            Image thumbnail = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            preview.setIcon(new ImageIcon(thumbnail));
            preview.setText("");
            return true;
        } catch (IOException | SecurityException ex) {
            return false;
        }
    }
}
