package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.ui.UiSupport;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import javax.swing.*;

public final class ReviewStepPanel extends JPanel {
    private final JTextArea preview = new JTextArea();
    private final PhotoPreviewLabel photoPreview = new PhotoPreviewLabel();
    public ReviewStepPanel(Runnable editEquipment, Runnable editDetails, Runnable confirm, Runnable cancel) {
        super(new BorderLayout()); JPanel page = UiSupport.page("Step 3: Review and Confirm Submission");
        preview.setEditable(false); preview.setLineWrap(true); preview.setWrapStyleWord(true);
        JPanel contents = new JPanel(new BorderLayout(12, 0));
        contents.add(new JScrollPane(preview), BorderLayout.CENTER);
        photoPreview.setVerticalAlignment(SwingConstants.TOP);
        contents.add(photoPreview, BorderLayout.EAST);
        page.add(contents);
        page.add(UiSupport.buttons(UiSupport.button("Edit Equipment", editEquipment),
                UiSupport.button("Edit Details", editDetails), UiSupport.button("Cancel", cancel),
                UiSupport.button("Confirm Submission (TODO)", confirm)), BorderLayout.SOUTH); add(page);
    }
    public void bind(Student student, RequestDraft draft) {
        var equipment = draft.equipment();
        photoPreview.bind(draft.photoPath());
        preview.setText("SKELETON PREVIEW — no validation or submission success is implied.\n\n"
                + "Reporter: " + student.getName() + " / " + student.getStudentId()
                + "\nEquipment: " + (equipment == null ? "(not selected)" : equipment.toString())
                + "\nType: " + (equipment == null ? "—" : equipment.getEquipmentType())
                + "\nLocation: " + (equipment == null ? "—" : equipment.getLocation())
                + "\nCategory: " + UiSupport.provided(draft.category())
                + "\nDescription: " + UiSupport.provided(draft.description())
                + "\nContact Info: " + UiSupport.provided(draft.contactInfo())
                + "\nPhoto Path: " + UiSupport.provided(draft.photoPath())
                + "\nDuplicate consent: " + draft.allowDuplicate()
                + "\n\nTODO: final revalidation / creation integration.");
    }
}
