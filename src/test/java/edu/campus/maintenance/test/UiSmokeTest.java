package edu.campus.maintenance.test;

import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

final class UiSmokeTest {
    static void run() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DemoData.reset(); RootPanel root = new RootPanel();
            Checks.throwsType(SecurityException.class, () -> root.navigate(Screen.PENDING), "anonymous cannot view admin data");
            Checks.check(!root.login("student01", "wrong"), "UI wrong credentials");
            Checks.check(root.login("student01", "DemoS01!"), "UI student login");
            Checks.check(root.currentScreen() == Screen.STUDENT_DASHBOARD, "student routing");
            Checks.throwsType(SecurityException.class, () -> root.navigate(Screen.PENDING), "student cannot navigate admin screen");
            button(root, "Submit Maintenance Request").doClick();
            Checks.check(root.currentScreen() == Screen.EQUIPMENT, "actual begin button");
            for (Component component : descendants(root)) if (component instanceof JComboBox<?> box
                    && box.getItemCount() > 0 && box.getItemAt(0) instanceof Equipment) box.setSelectedIndex(0);
            Checks.check(root.draft().equipment() != null, "equipment combo binds draft");
            button(root, "Next").doClick(); Checks.check(root.currentScreen() == Screen.DETAILS, "equipment Next navigation");
            Checks.check(descendants(root).stream().anyMatch(c -> c instanceof JTextField field
                    && field.getText().equals("0900-000-101")), "contact field auto-fill rendered");
            button(root, "Validate and Next").doClick();
            Checks.check(root.currentScreen() == Screen.DETAILS, "TODO validator blocks normal progress");
            for (Screen screen : new Screen[]{Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT}) {
                root.navigate(screen); Checks.check(root.currentScreen() == screen, "wizard preview " + screen.name());
            }
            Checks.check(descendants(root).stream().anyMatch(c -> c instanceof JTextArea area && area.getText().contains("NOT SUBMITTED")), "receipt does not claim success");
            root.navigate(Screen.REVIEW); button(root, "Confirm Submission (TODO)").doClick();
            Checks.check(MemoryStore.shared().requests().size() == 7, "UI confirmation cannot create a fake case");
            root.logout(); Checks.check(root.currentScreen() == Screen.LOGIN && root.draft().equipment() == null, "logout clears UI draft");
            for (String username : new String[]{"admin01", "admin02"}) {
                Checks.check(root.login(username, username.equals("admin01") ? "DemoA01!" : "DemoA02!"), "UI admin login");
                Checks.check(root.currentScreen() == Screen.ADMIN_DASHBOARD, "admin routing");
                Checks.throwsType(SecurityException.class, () -> root.navigate(Screen.DETAILS), "admin cannot enter student draft");
                root.navigate(Screen.NOTIFICATIONS); root.navigate(Screen.PENDING);
                Checks.check(descendants(root).stream().anyMatch(c -> c instanceof JTable table && table.getRowCount() == 2), "pending table populated");
                root.logout();
            }
        });
    }
    private static JButton button(Container root, String text) {
        return descendants(root).stream().filter(c -> c instanceof JButton b && b.getText().equals(text))
                .map(c -> (JButton)c).findFirst().orElseThrow();
    }
    private static List<Component> descendants(Container root) {
        List<Component> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            result.add(child); if (child instanceof Container container) result.addAll(descendants(container));
        }
        return result;
    }
}
