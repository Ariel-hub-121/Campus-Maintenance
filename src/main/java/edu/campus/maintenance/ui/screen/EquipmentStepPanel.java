package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.UiSupport;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import javax.swing.*;

public final class EquipmentStepPanel extends JPanel {
    private final RequestDraft draft;
    private final JComboBox<String> location = new JComboBox<>();
    private final JComboBox<Equipment> equipment = new JComboBox<>();
    private final JTextArea details = new JTextArea(5, 45);
    private boolean binding;
    public EquipmentStepPanel(RequestDraft draft, Runnable next, Runnable cancel) {
        super(new BorderLayout()); this.draft = draft;
        JPanel page = UiSupport.page("Step 1: Select Location and Equipment");
        JPanel body = new JPanel(new BorderLayout(12, 12));
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 10));
        fields.add(new JLabel("Location")); fields.add(location);
        fields.add(new JLabel("Equipment")); fields.add(equipment);
        body.add(fields, BorderLayout.NORTH); details.setEditable(false);
        body.add(new JScrollPane(details), BorderLayout.CENTER);
        page.add(body); page.add(UiSupport.buttons(UiSupport.button("Cancel", cancel),
                UiSupport.button("Next", next)), BorderLayout.SOUTH); add(page);
        location.addActionListener(e -> { if (!binding) loadEquipment(null); });
        equipment.addActionListener(e -> { if (!binding) selectEquipment(); });
    }
    public void bind() {
        Equipment selected = draft.equipment(); binding = true;
        location.removeAllItems();
        MemoryStore.shared().equipment().stream().map(Equipment::getLocation).distinct()
                .forEach(location::addItem);
        if (selected != null) location.setSelectedItem(selected.getLocation());
        binding = false; loadEquipment(selected);
    }
    private void loadEquipment(Equipment selected) {
        binding = true; equipment.removeAllItems();
        for (Equipment item : Equipment.queryEquipment((String) location.getSelectedItem())) equipment.addItem(item);
        equipment.setSelectedItem(selected); binding = false; selectEquipment();
    }
    private void selectEquipment() {
        Equipment item = (Equipment) equipment.getSelectedItem(); draft.setEquipment(item);
        details.setText(item == null ? "Select equipment from the fixed catalog."
                : "Equipment ID: " + item.getEquipmentId() + "\nName: " + item.getEquipmentName()
                + "\nType: " + item.getEquipmentType() + "\nLocation: " + item.getLocation());
    }
}
