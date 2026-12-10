package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.application.RequestFlow;
import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.support.*;
import edu.campus.maintenance.ui.Screen;
import edu.campus.maintenance.ui.dialog.InvalidPhotoDialog;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import java.io.File;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class DetailsStepPanel extends JPanel {
    private final RequestDraft draft;
    private final RequestFlow flow;
    private final JTextField name = new JTextField(14);
    private final JTextField studentId = new JTextField(14);
    private final JComboBox<String> category = new JComboBox<>();
    private final JTextArea description = new JTextArea(4, 16);
    private final JTextField contact = new JTextField(14);
    private final JTextField photo = new JTextField(14);
    private final PhotoPreviewLabel preview = new PhotoPreviewLabel();
    public DetailsStepPanel(RequestDraft draft, RequestFlow flow, Runnable back, Runnable next, Runnable cancel) {
        super(new BorderLayout(0, 10));
        this.draft = draft;
        this.flow = flow;
        setBackground(PAPER);
        add(header(Screen.DETAILS, "Provide Issue Details"), BorderLayout.NORTH);

        name.setEditable(false); studentId.setEditable(false); photo.setEditable(false);
        category.addItem(""); IssueCategories.VALUES.forEach(category::addItem);
        for (JComponent field : new JComponent[]{name, studentId, category, description, contact, photo}) input(field);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        JPanel fields = form();
        addField(fields, "Name (read-only)", name);
        addField(fields, "Student ID (read-only)", studentId);
        addField(fields, "Issue Category *", category);
        addField(fields, "Description *", new JScrollPane(description));
        addField(fields, "Contact Info (optional)", contact);
        JPanel formBody = new JPanel(new BorderLayout());
        formBody.setBackground(PAPER);
        formBody.add(fields, BorderLayout.NORTH);
        JScrollPane formScroll = new JScrollPane(formBody,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel attachment = new JPanel(new BorderLayout());
        attachment.setOpaque(false);
        JPanel photoField = form();
        addField(photoField, "Photo Path (optional)", photo);
        attachment.add(photoField, BorderLayout.NORTH);
        attachment.add(photoFrame(preview), BorderLayout.CENTER);
        JPanel photoActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        photoActions.setOpaque(false);
        photoActions.add(actionButton("Choose Photo", this::choosePhoto, false));
        photoActions.add(actionButton("Remove Photo", () -> { photo.setText(""); preview.bind(""); save(); }, false));
        attachment.add(photoActions, BorderLayout.SOUTH);

        add(content(section("Request Details", formScroll), section("Photo Preview", attachment)), BorderLayout.CENTER);
        add(footer(actionButton("Validate and Next", () -> { save(); next.run(); }, true),
                actionButton("Back", () -> { save(); back.run(); }, false),
                actionButton("Cancel", () -> { save(); cancel.run(); }, false)), BorderLayout.SOUTH);
    }
    public void bind(Student student) {
        name.setText(student.getName()); studentId.setText(student.getStudentId());
        category.setSelectedItem(draft.category()); description.setText(draft.description());
        contact.setText(draft.contactInfo()); photo.setText(draft.photoPath());
        preview.bind(draft.photoPath());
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

        File file = chooser.getSelectedFile();
        String path = file.getAbsolutePath();

        if (!DetailsRules.validatePhoto(path) || !preview.showPhoto(file)) {
            InvalidPhotoDialog.show(this);
            return;
        }

        photo.setText(path);
        save();
    }
}
