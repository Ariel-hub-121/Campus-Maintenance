package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.Screen;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class EquipmentStepPanel extends JPanel {
    private final RequestDraft draft;
    private final JComboBox<String> location = new JComboBox<>();
    private final JComboBox<Equipment> equipment = new JComboBox<>();
    private final JTextArea details = new JTextArea(5, 45);
    private boolean binding;
    public EquipmentStepPanel(RequestDraft draft, Runnable next, Runnable cancel) {
        super(new BorderLayout(0, 10));
        this.draft = draft;
        setBackground(PAPER);
        add(header(Screen.EQUIPMENT, "Select Location and Equipment"), BorderLayout.NORTH);

        input(location);
        input(equipment);
        JPanel fields = form();
        addField(fields, "Location", location);
        addField(fields, "Equipment", equipment);
        JPanel selection = new JPanel(new BorderLayout());
        selection.setOpaque(false);
        selection.add(fields, BorderLayout.NORTH);
        details.setEditable(false);
        add(content(section("Equipment Selection", selection),
                section("Equipment Details", paperText(details))), BorderLayout.CENTER);
        add(footer(actionButton("Next", next, true), actionButton("Cancel", cancel, false)), BorderLayout.SOUTH);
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
