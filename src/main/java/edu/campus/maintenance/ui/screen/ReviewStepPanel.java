package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.ui.UiSupport;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import javax.swing.*;

public final class ReviewStepPanel extends JPanel {
    private final JTextArea preview = new JTextArea();
    public ReviewStepPanel(Runnable editEquipment, Runnable editDetails, Runnable confirm, Runnable cancel) {
        super(new BorderLayout()); JPanel page = UiSupport.page("Step 3: Review and Confirm Submission");
        preview.setEditable(false); preview.setLineWrap(true); preview.setWrapStyleWord(true);
        page.add(new JScrollPane(preview));
        page.add(UiSupport.buttons(UiSupport.button("Edit Equipment", editEquipment),
                UiSupport.button("Edit Details", editDetails), UiSupport.button("Cancel", cancel),
                UiSupport.button("Confirm Submission (TODO)", confirm)), BorderLayout.SOUTH); add(page);
    }
    public void bind(Student student, RequestDraft draft) {
        var equipment = draft.equipment();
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
                + "\n\nTODO: photo thumbnail binding and final revalidation / creation integration.");
    }
}
