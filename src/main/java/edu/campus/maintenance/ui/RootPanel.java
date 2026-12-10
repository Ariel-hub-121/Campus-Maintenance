package edu.campus.maintenance.ui;

import edu.campus.maintenance.application.*;
import edu.campus.maintenance.domain.*;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.support.FeatureNotImplementedException;
import edu.campus.maintenance.ui.dialog.*;
import edu.campus.maintenance.ui.screen.*;
import edu.campus.maintenance.ui.state.RequestDraft;
import java.awt.*;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import javax.swing.*;

public final class RootPanel extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final SessionContext session = new SessionContext();
    private final RequestDraft draft = new RequestDraft();
    private final RequestFlow flow = new RequestFlow();
    private Screen currentScreen = Screen.LOGIN;
    private MaintenanceRequest submitted;
    private Map<String, Boolean> lastNotificationResults = Map.of();
    private boolean submitting;
    private final LoginPanel login;
    private final StudentDashboardPanel studentDashboard;
    private final AdministratorDashboardPanel adminDashboard;
    private final EquipmentStepPanel equipment;
    private final DetailsStepPanel details;
    private final ReviewStepPanel review;
    private final ReceiptStepPanel receipt;
    private final NotificationListPanel notifications;
    private final PendingRequestListPanel pending;
    private final RequestWizardPanel wizard;
    private final Predicate<Component> confirmCancellation;

    public RootPanel() {
        this(CancelConfirmationDialog::confirm);
    }

    /** Implementation supplement: supply a confirmation decision for headless UI tests. */
    public RootPanel(Predicate<Component> confirmCancellation) {
        super(new BorderLayout());
        this.confirmCancellation = Objects.requireNonNull(confirmCancellation);
        JLabel banner = new JLabel("SKELETON — business validation / creation / delivery are TODO; preview is not submission.");
        banner.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        banner.setOpaque(true); banner.setBackground(new Color(255, 244, 206)); add(banner, BorderLayout.NORTH);
        login = new LoginPanel((name, password) -> {
            if (!login(name, password)) UiSupport.message(this, "Login Failed", "帳號或密碼錯誤。");
        });
        studentDashboard = new StudentDashboardPanel(this::beginRequest, this::logout);
        adminDashboard = new AdministratorDashboardPanel(() -> navigate(Screen.NOTIFICATIONS),
                () -> navigate(Screen.PENDING), this::logout);
        equipment = new EquipmentStepPanel(draft, () -> {
            if (draft.equipment() == null) RequiredFieldsDialog.show(this); else navigate(Screen.DETAILS);
        }, this::cancel);
        details = new DetailsStepPanel(draft, flow, () -> edit(Screen.EQUIPMENT), this::validateAndNext, this::cancel);
        review = new ReviewStepPanel(() -> edit(Screen.EQUIPMENT), () -> edit(Screen.DETAILS), this::confirm, this::cancel);
        receipt = new ReceiptStepPanel(() -> navigate(Screen.STUDENT_DASHBOARD));
        notifications = new NotificationListPanel(() -> navigate(Screen.NOTIFICATIONS), () -> navigate(Screen.ADMIN_DASHBOARD));
        pending = new PendingRequestListPanel(() -> navigate(Screen.PENDING), () -> navigate(Screen.ADMIN_DASHBOARD));
        wizard = new RequestWizardPanel(target -> {
            if (currentScreen == Screen.DETAILS) details.save();
            draft.resetDuplicateConsent(); navigate(target);
        });
        wizard.addStep(Screen.EQUIPMENT, equipment); wizard.addStep(Screen.DETAILS, details);
        wizard.addStep(Screen.REVIEW, review); wizard.addStep(Screen.RECEIPT, receipt);
        body.add(login, Screen.LOGIN.name()); body.add(studentDashboard, Screen.STUDENT_DASHBOARD.name());
        body.add(adminDashboard, Screen.ADMIN_DASHBOARD.name()); body.add(notifications, Screen.NOTIFICATIONS.name());
        body.add(pending, Screen.PENDING.name()); body.add(wizard, "WIZARD"); add(body); navigate(Screen.LOGIN);
    }
    public boolean login(String username, String password) {
        draft.clear(); submitted = null; lastNotificationResults = Map.of();
        var user = session.login(username, password);
        if (user.isEmpty()) { navigate(Screen.LOGIN); return false; }
        navigate(user.get() instanceof Student ? Screen.STUDENT_DASHBOARD : Screen.ADMIN_DASHBOARD);
        return true;
    }
    public void logout() {
        draft.clear(); submitted = null; lastNotificationResults = Map.of(); session.logout(); login.clear(); navigate(Screen.LOGIN);
    }
    public void beginRequest() {
        draft.begin(student()); submitted = null; lastNotificationResults = Map.of(); navigate(Screen.EQUIPMENT);
    }
    public void navigate(Screen screen) {
        if (screen == Screen.LOGIN && session.currentUser() != null) {
            throw new IllegalStateException("Use logout() before returning to Login");
        }
        switch (screen) {
            case LOGIN -> cards.show(body, Screen.LOGIN.name());
            case STUDENT_DASHBOARD -> { studentDashboard.bind(student()); cards.show(body, screen.name()); }
            case ADMIN_DASHBOARD -> { adminDashboard.bind(admin()); cards.show(body, screen.name()); }
            case NOTIFICATIONS -> { notifications.bind(admin()); cards.show(body, screen.name()); }
            case PENDING -> { pending.bind(admin()); cards.show(body, screen.name()); }
            case EQUIPMENT, DETAILS, REVIEW, RECEIPT -> {
                Student student = student();
                if (screen == Screen.EQUIPMENT) equipment.bind();
                if (screen == Screen.DETAILS) details.bind(student);
                if (screen == Screen.REVIEW) review.bind(student, draft);
                if (screen == Screen.RECEIPT) receipt.bind(submitted);
                wizard.showStep(screen); cards.show(body, "WIZARD");
            }
        }
        currentScreen = screen;
    }
    private void edit(Screen screen) { draft.resetDuplicateConsent(); navigate(screen); }
    private void validateAndNext() {
        try {
            if (!Boolean.TRUE.equals(flow.validateDetails(student(), draft))) { RequiredFieldsDialog.show(this); return; }
            if (!Boolean.TRUE.equals(flow.validatePhoto(draft.photoPath()))) { InvalidPhotoDialog.show(this); return; }
            if (Boolean.TRUE.equals(flow.checkDuplicate(draft.equipment()))) {
                if (!DuplicateRequestDialog.submitAnyway(this)) { edit(Screen.DETAILS); return; }
                draft.confirmCurrentDuplicate();
            }
            navigate(Screen.REVIEW);
        } catch (FeatureNotImplementedException ex) { UiSupport.message(this, "Not Implemented", ex.getMessage()); }
    }
    private void confirm() {
        if (submitting) return;
        submitting = true;
        try {
            SubmissionOutcome outcome = flow.submit(student(), draft);
            switch (outcome.status()) {
                case MISSING_REQUIRED_FIELDS -> {
                    RequiredFieldsDialog.show(this);
                    edit(draft.equipment() == null ? Screen.EQUIPMENT : Screen.DETAILS);
                }
                case INVALID_PHOTO -> {
                    InvalidPhotoDialog.show(this);
                    edit(Screen.DETAILS);
                }
                case UNCONFIRMED_DUPLICATE -> {
                    if (!DuplicateRequestDialog.submitAnyway(this)) { edit(Screen.DETAILS); return; }
                    draft.confirmCurrentDuplicate();
                    // SC15 / BR07: refresh Review so the recorded duplicate consent is visible before final confirm.
                    navigate(Screen.REVIEW);
                }
                case CREATED -> {
                    MaintenanceRequest request = outcome.request();
                    if (request == null || !MemoryStore.shared().containsRequest(request)) {
                        UiSupport.message(this, "Submission Error", "案件未確認寫入正式儲存，不顯示成功回執。");
                        return;
                    }
                    submitted = request;
                    lastNotificationResults = outcome.notificationResults();
                    draft.clear();
                    navigate(Screen.RECEIPT);
                }
                case REJECTED -> UiSupport.message(this, "Submission Rejected", outcome.message());
            }
        } catch (FeatureNotImplementedException ex) {
            UiSupport.message(this, "Not Implemented", ex.getMessage());
        } finally {
            submitting = false;
        }
    }
    private void cancel() {
        if (!confirmCancellation.test(this)) return;
        Student student = student();
        flow.cancel(student, draft);
        submitted = null;
        lastNotificationResults = Map.of();
        equipment.bind();
        details.bind(student);
        review.bind(student, draft);
        navigate(Screen.STUDENT_DASHBOARD);
    }
    private Student student() {
        if (session.currentUser() instanceof Student student) return student;
        throw new SecurityException("Student login required");
    }
    private Administrator admin() {
        if (session.currentUser() instanceof Administrator admin) return admin;
        throw new SecurityException("Administrator login required");
    }
    /** Implementation supplement: exposes UI state for integration smoke tests only. */
    public Screen currentScreen() { return currentScreen; }
    public RequestDraft draft() { return draft; }
    public Map<String, Boolean> lastNotificationResults() { return lastNotificationResults; }
}
