package edu.campus.maintenance.test;

import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.Administrator;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.MaintenanceRequest;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.*;
import edu.campus.maintenance.ui.screen.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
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
            Checks.check(root.currentScreen() == Screen.DETAILS, "required fields validator blocks normal progress");
            for (Screen screen : new Screen[]{Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT}) {
                previewButton(root, screen).doClick();
                Checks.check(root.currentScreen() == screen, "wizard preview " + screen.name());
            }
            Checks.check(descendants(root).stream().anyMatch(c -> c instanceof JTextArea area && area.getText().contains("NOT SUBMITTED")), "receipt does not claim success");
            root.navigate(Screen.REVIEW); button(root, "Confirm Submission").doClick();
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
        var photos = Files.createTempDirectory("campus-draft-");
        var photo = photos.resolve("initial.png");
        var replacement = photos.resolve("replacement.png");
        try {
            ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", photo.toFile());
            ImageIO.write(new BufferedImage(300, 100, BufferedImage.TYPE_INT_RGB), "png", replacement.toFile());
            SwingUtilities.invokeAndWait(() -> {
                verifyBackPreservesDraft(photo.toString());
                verifyCancellation(photo.toString());
                verifyReviewPhoto(photo.toString(), replacement.toString());
            });
        } finally {
            Files.deleteIfExists(replacement);
            Files.deleteIfExists(photo);
            Files.deleteIfExists(photos);
        }
    }

    private static void verifyReviewPhoto(String photo, String replacement) {
        DemoData.reset();
        var root = new RootPanel();
        Checks.check(root.login("student01", "DemoS01!"), "Review photo student login");
        button(root, "Submit Maintenance Request").doClick();
        var draft = root.draft();
        draft.setDetails("OTHER", "Photo preview", "", photo);
        var review = descendants(root).stream().filter(ReviewStepPanel.class::isInstance)
                .map(ReviewStepPanel.class::cast).findFirst().orElseThrow();
        var reviewButton = previewButton(root, Screen.REVIEW);

        reviewButton.doClick();
        var original = thumbnail(review);
        Checks.check(root.currentScreen() == Screen.REVIEW && original != null
                && original.getIconWidth() == 2 && original.getIconHeight() == 2,
                "Review shows the original photo at its natural size");

        button(root, "Edit Details").doClick();
        Checks.check(root.currentScreen() == Screen.DETAILS, "Review Edit Details opens Details");
        // Model the draft update made after accepting a replacement in the native file chooser.
        draft.setDetails(draft.category(), draft.description(), draft.contactInfo(), replacement);
        root.navigate(Screen.DETAILS);
        var details = descendants(root).stream().filter(DetailsStepPanel.class::isInstance)
                .map(DetailsStepPanel.class::cast).findFirst().orElseThrow();
        var detailsThumbnail = thumbnail(details);
        reviewButton.doClick();
        var updated = thumbnail(review);
        Checks.check(root.currentScreen() == Screen.REVIEW && updated != null
                && updated.getIconWidth() == 150 && updated.getIconHeight() == 50,
                "Review shows the replacement scaled with its aspect ratio intact");
        Checks.check(detailsThumbnail != null && detailsThumbnail.getIconWidth() == updated.getIconWidth()
                && detailsThumbnail.getIconHeight() == updated.getIconHeight(),
                "Review uses the same thumbnail dimensions as Details");

        button(root, "Edit Details").doClick();
        button(root, "Remove Photo").doClick();
        reviewButton.doClick();
        Checks.check(thumbnail(review) == null && draft.photoPath().isEmpty(),
                "Review clears the thumbnail after removing the photo in Details");
    }

    private static void verifyBackPreservesDraft(String photoPath) {
        DemoData.reset();
        var root = new RootPanel();
        Checks.check(root.login("student01", "DemoS01!"), "AC08 student login");
        button(root, "Submit Maintenance Request").doClick();
        var equipment = MemoryStore.shared().equipment().getFirst();
        var draft = root.draft();
        draft.setEquipment(equipment);
        draft.setDetails("OTHER", "AC08 description", "AC08 contact", photoPath);
        button(root, "Next").doClick();
        Checks.check(root.currentScreen() == Screen.DETAILS, "AC08 opens Details");
        draft.confirmCurrentDuplicate();

        button(root, "Back").doClick();
        Checks.check(root.currentScreen() == Screen.EQUIPMENT, "AC08 Back returns to Equipment");
        Checks.check(!draft.allowDuplicate(), "AC08 Back resets consent even when the draft is unchanged");
        Checks.check(draft.equipment() == equipment && draft.category().equals("OTHER")
                && draft.description().equals("AC08 description") && draft.contactInfo().equals("AC08 contact")
                && draft.photoPath().equals(photoPath), "AC08 Back preserves all draft fields");

        button(root, "Next").doClick();
        var details = descendants(root).stream().filter(DetailsStepPanel.class::isInstance)
                .map(DetailsStepPanel.class::cast).findFirst().orElseThrow();
        Checks.check(root.currentScreen() == Screen.DETAILS && hasThumbnail(details),
                "AC08 the photo preview renders after reopening Details");
    }
    private static void verifyCancellation(String photoPath) {
        DemoData.reset();
        var store = MemoryStore.shared();
        var equipment = store.equipment().getFirst();
        var requests = store.requests();
        var notificationsBefore = notifications(store);
        var discard = new AtomicBoolean();
        var root = new RootPanel(owner -> discard.get());
        Checks.check(root.login("student01", "DemoS01!"), "AC09 student login");
        var details = descendants(root).stream().filter(DetailsStepPanel.class::isInstance)
                .map(DetailsStepPanel.class::cast).findFirst().orElseThrow();
        var review = descendants(root).stream().filter(ReviewStepPanel.class::isInstance)
                .map(ReviewStepPanel.class::cast).findFirst().orElseThrow();
        var draft = root.draft();
        for (Screen step : List.of(Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW)) {
            discard.set(false);
            button(root, "Submit Maintenance Request").doClick();
            Checks.check(draft.equipment() == null && draft.photoPath().isEmpty(), "AC09 new request starts clean");
            draft.setEquipment(equipment);
            draft.setDetails("OTHER", "AC09 draft description", "AC09 contact", photoPath);
            draft.confirmCurrentDuplicate();
            root.navigate(Screen.DETAILS);
            root.navigate(Screen.REVIEW);
            root.navigate(step);
            var cancel = descendants(root).stream().filter(c -> c instanceof JButton b && b.getText().equals("Cancel"))
                    .map(JButton.class::cast).filter(b -> belongsToStep(b, step)).findFirst().orElseThrow();
            Checks.check(hasThumbnail(details), "AC09 photo preview is populated");

            cancel.doClick();
            Checks.check(root.currentScreen() == step, "AC09 Continue Editing stays on " + step);
            Checks.check(draft.equipment() == equipment && draft.category().equals("OTHER")
                    && draft.description().equals("AC09 draft description") && draft.contactInfo().equals("AC09 contact")
                    && draft.photoPath().equals(photoPath) && draft.allowDuplicate() && hasThumbnail(details),
                    "AC09 Continue Editing keeps all draft fields and preview");
            Checks.check(store.requests().equals(requests), "AC09 Continue Editing preserves requests");
            Checks.check(notifications(store).equals(notificationsBefore), "AC09 Continue Editing preserves notifications");

            discard.set(true);
            cancel.doClick();
            Checks.check(root.currentScreen() == Screen.STUDENT_DASHBOARD, "AC09 discard returns to student dashboard");
            Checks.check(draft.equipment() == null && draft.category().isEmpty() && draft.description().isEmpty()
                    && draft.contactInfo().isEmpty() && draft.photoPath().isEmpty() && !draft.allowDuplicate(),
                    "AC09 discard clears all draft fields");
            Checks.check(!hasThumbnail(details) && thumbnail(review) == null
                    && descendants(review).stream().filter(JTextArea.class::isInstance)
                    .map(JTextArea.class::cast).noneMatch(area -> area.getText().contains("AC09 draft description")),
                    "AC09 discard clears photo and review previews");
            Checks.check(store.requests().equals(requests), "AC09 discard preserves requests");
            Checks.check(notifications(store).equals(notificationsBefore), "AC09 discard preserves notifications");
        }
    }
    private static boolean belongsToStep(JButton button, Screen step) {
        return switch (step) {
            case EQUIPMENT -> SwingUtilities.getAncestorOfClass(EquipmentStepPanel.class, button) != null;
            case DETAILS -> SwingUtilities.getAncestorOfClass(DetailsStepPanel.class, button) != null;
            case REVIEW -> SwingUtilities.getAncestorOfClass(ReviewStepPanel.class, button) != null;
            default -> false;
        };
    }
    private static boolean hasThumbnail(DetailsStepPanel details) {
        return thumbnail(details) != null;
    }
    private static Icon thumbnail(Container panel) {
        return descendants(panel).stream().filter(c -> c instanceof JLabel label && label.getIcon() != null)
                .map(c -> ((JLabel) c).getIcon()).findFirst().orElse(null);
    }
    private static List<List<MaintenanceRequest>> notifications(MemoryStore store) {
        return store.users().stream().filter(Administrator.class::isInstance).map(Administrator.class::cast)
                .map(Administrator::getNotifications).toList();
    }
    private static JButton previewButton(Container root, Screen screen) {
        return descendants(root).stream().filter(c -> c instanceof JButton button
                        && ("Preview: " + screen).equals(button.getToolTipText()))
                .map(JButton.class::cast).findFirst().orElseThrow();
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
