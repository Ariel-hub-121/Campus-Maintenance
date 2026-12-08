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
    private final JLabel preview = new JLabel("Photo preview: TODO validation integration");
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
        if (draft.photoPath().isBlank()) { preview.setIcon(null); preview.setText("No photo selected"); }
    }
    public void save() {
        draft.setDetails((String) category.getSelectedItem(), description.getText(), contact.getText(), photo.getText());
    }
    private void choosePhoto() {
        save(); JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String path = chooser.getSelectedFile().getPath();
        try {
            if (!Boolean.TRUE.equals(flow.validatePhoto(path))) { InvalidPhotoDialog.show(this); return; }
            // UI rendering only; the domain validator must approve before this branch can run.
            var image = ImageIO.read(chooser.getSelectedFile());
            if (image == null) { InvalidPhotoDialog.show(this); return; }
            photo.setText(path); preview.setText("");
            preview.setIcon(new ImageIcon(image.getScaledInstance(150, 95, Image.SCALE_SMOOTH))); save();
        } catch (FeatureNotImplementedException ex) {
            UiSupport.message(this, "Not Implemented", ex.getMessage());
        } catch (IOException ex) { InvalidPhotoDialog.show(this); }
    }
}
