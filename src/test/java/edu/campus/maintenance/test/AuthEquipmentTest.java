package edu.campus.maintenance.test;

import edu.campus.maintenance.application.SessionContext;
import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.domain.Administrator;
import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.Student;
import edu.campus.maintenance.domain.User;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.RootPanel;
import edu.campus.maintenance.ui.Screen;
import edu.campus.maintenance.ui.screen.EquipmentStepPanel;
import edu.campus.maintenance.ui.screen.LoginPanel;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Member A (P01): login / logout / role routing (SC18, UC07) and
 * location-equipment selection
 * (SC12, AC02, BR01). Uses the real D0 data, the real SessionContext and the
 * real Swing controls.
 * Run alone: java -cp build/classes:build/test-classes
 * edu.campus.maintenance.test.AuthEquipmentTest
 */
public final class AuthEquipmentTest {
    private AuthEquipmentTest() {
    }

    public static void main(String[] args) throws Exception {
        run();
        System.out.println("PASS AuthEquipmentTest assertions=" + Checks.assertions);
    }

    static void run() throws Exception {
        sessionRules();
        userLoginRules();
        equipmentQueryRules();
        onEdt(AuthEquipmentTest::loginScreenRules);
        onEdt(AuthEquipmentTest::equipmentScreenRules);
    }

    // ----------------------------------------------------------------
    // SessionContext / User

    private static void sessionRules() {
        DemoData.reset();
        SessionContext session = new SessionContext();
        Checks.check(session.currentUser() == null, "no user before login");

        Object[][] accounts = {
                { "student01", "DemoS01!", Student.class, "S001" }, { "student02", "DemoS02!", Student.class, "S002" },
                { "admin01", "DemoA01!", Administrator.class, "A001" },
                { "admin02", "DemoA02!", Administrator.class, "A002" } };
        for (Object[] account : accounts) {
            User user = session.login((String) account[0], (String) account[1]).orElseThrow();
            Checks.check(user.getClass() == account[2], account[0] + " resolves to its own subtype");
            Checks.check(session.currentUser() == user, account[0] + " is the active session user");
            String id = user instanceof Student s ? s.getStudentId() : ((Administrator) user).getAdminId();
            Checks.check(id.equals(account[3]), account[0] + " role id");
        }

        String[][] rejected = { { "student01", "wrong" }, { "student01", "" }, { "", "DemoS01!" }, { "", "" },
                { "nobody", "DemoS01!" }, { "student01", "DemoA01!" }, { "student01", "demos01!" },
                { "STUDENT01", "DemoS01!" },
                { " student01", "DemoS01!" }, { null, null }, { "student01", null } };
        for (String[] attempt : rejected) {
            Optional<User> result = session.login(attempt[0], attempt[1]);
            Checks.check(result.isEmpty(), "rejected: " + attempt[0] + "/" + attempt[1]);
            Checks.check(session.currentUser() == null, "failed login leaves no session user");
        }

        session.login("admin01", "DemoA01!").orElseThrow();
        session.login("student01", "wrong");
        Checks.check(session.currentUser() == null, "failed login never keeps the previous (admin) session");

        session.login("student01", "DemoS01!").orElseThrow();
        Checks.check(session.login("admin02", "DemoA02!").orElseThrow() instanceof Administrator
                && session.currentUser() instanceof Administrator, "second login replaces the first session");

        session.logout();
        Checks.check(session.currentUser() == null, "logout clears the session");
        session.logout();
        Checks.check(session.currentUser() == null, "logout is idempotent");
    }

    private static void userLoginRules() {
        DemoData.reset();
        User student = MemoryStore.shared().users().stream()
                .filter(u -> u.getUsername().equals("student01")).findFirst().orElseThrow();
        Checks.check(Boolean.TRUE.equals(student.login("student01", "DemoS01!")), "User.login accepts own credentials");
        Checks.check(Boolean.FALSE.equals(student.login("student01", "DemoS02!")),
                "User.login rejects another password");
        Checks.check(Boolean.FALSE.equals(student.login("student02", "DemoS01!")),
                "User.login rejects another username");
        Checks.check(Boolean.FALSE.equals(student.login(null, null)), "User.login tolerates null");
        student.logout();
        Checks.check(Boolean.TRUE.equals(student.login("student01", "DemoS01!")), "logout does not alter the account");
        Checks.check(student.getName().equals("林示範") && student.getPhone().equals("0900-000-101"),
                "name and default phone come from the login object");
    }

    // ---------------------------------------------------------------- Equipment
    // (domain)

    private static void equipmentQueryRules() {
        DemoData.reset();
        String[][] catalog = {
                { "A101", "EQ-A101-P01", "EQ-A101-AC01" }, { "A102", "EQ-A102-L01", "EQ-A102-D01" },
                { "B201", "EQ-B201-N01", "EQ-B201-P01" } };
        for (String[] row : catalog) {
            List<Equipment> found = Equipment.queryEquipment(row[0]);
            Checks.check(found.size() == 2, row[0] + " has exactly two fixed items");
            Checks.check(found.get(0).getEquipmentId().equals(row[1]) && found.get(1).getEquipmentId().equals(row[2]),
                    row[0] + " items and order");
            Checks.check(found.stream().allMatch(e -> e.getLocation().equals(row[0])), row[0] + " location binding");
            Checks.check(MemoryStore.shared().equipment().containsAll(found), row[0] + " returns shared store objects");
        }
        for (String unknown : new String[] { "A999", "", " ", "a101", " A101", "A101 " }) {
            Checks.check(Equipment.queryEquipment(unknown).isEmpty(), "no equipment for location '" + unknown + "'");
        }
        Checks.check(Equipment.queryEquipment(null).isEmpty(), "null location yields an empty list, not an exception");

        Checks.throwsType(UnsupportedOperationException.class,
                () -> Equipment.queryEquipment("A101").add(MemoryStore.shared().equipment().getFirst()),
                "query result cannot be used to add equipment");
        Checks.throwsType(UnsupportedOperationException.class,
                () -> MemoryStore.shared().equipment().add(MemoryStore.shared().equipment().getFirst()),
                "store snapshot cannot be used to add equipment");
        Checks.throwsType(NullPointerException.class,
                () -> new Equipment("EQ-X", null, "TYPE", "A101"), "equipment must be complete");

        Equipment ac = Equipment.queryEquipment("A101").get(1);
        Checks.check(ac.getEquipmentId().equals("EQ-A101-AC01") && ac.getEquipmentName().equals("分離式冷氣")
                && ac.getEquipmentType().equals("AIR_CONDITIONER") && ac.getLocation().equals("A101"),
                "four detail getters");
        Checks.check(ac.toString().equals("EQ-A101-AC01 — 分離式冷氣"), "combo label shows id and name");
    }

    // ---------------------------------------------------------------- UC07 through
    // the real controls

    private static void loginScreenRules() {
        DemoData.reset();
        RootPanel root = new RootPanel();
        Checks.check(root.currentScreen() == Screen.LOGIN, "application starts on Login");
        for (Screen screen : new Screen[] { Screen.STUDENT_DASHBOARD, Screen.ADMIN_DASHBOARD, Screen.NOTIFICATIONS,
                Screen.PENDING, Screen.EQUIPMENT, Screen.DETAILS }) {
            Checks.throwsType(SecurityException.class, () -> root.navigate(screen),
                    "anonymous cannot open " + screen.name());
        }
        Checks.throwsType(SecurityException.class, root::beginRequest, "anonymous cannot begin a request");

        JTextField username = usernameField(root);
        JPasswordField password = (JPasswordField) one(root, JPasswordField.class);
        JButton logIn = button(root, "Log In");

        // wrong credentials stay on Login and always wipe the password field
        username.setText("student01");
        password.setText("wrong");
        logIn.doClick();
        Checks.check(root.currentScreen() == Screen.LOGIN, "wrong password stays on Login");
        Checks.check(password.getPassword().length == 0, "password field is wiped after a failed attempt");
        Checks.throwsType(SecurityException.class, () -> root.navigate(Screen.STUDENT_DASHBOARD),
                "no session after failure");
        username.setText("");
        password.setText("");
        logIn.doClick();
        Checks.check(root.currentScreen() == Screen.LOGIN, "empty form stays on Login");

        // student: dashboard shows the logged-in identity, never an admin screen
        username.setText("student01");
        password.setText("DemoS01!");
        logIn.doClick();
        Checks.check(root.currentScreen() == Screen.STUDENT_DASHBOARD, "student is routed to the student dashboard");
        Checks.check(password.getPassword().length == 0, "password field is wiped after success");
        Checks.check(hasLabel(root, "林示範 / S001"), "student dashboard shows name and student id");
        for (Screen screen : new Screen[] { Screen.ADMIN_DASHBOARD, Screen.NOTIFICATIONS, Screen.PENDING }) {
            Checks.throwsType(SecurityException.class, () -> root.navigate(screen),
                    "student cannot open " + screen.name());
        }
        Checks.throwsType(IllegalStateException.class, () -> root.navigate(Screen.LOGIN),
                "a logged-in user must log out before returning to Login");
        button(root, "Log Out").doClick();
        Checks.check(root.currentScreen() == Screen.LOGIN, "log out returns to Login");
        Checks.check(username.getText().isEmpty(), "log out clears the username field");
        Checks.throwsType(SecurityException.class, () -> root.navigate(Screen.STUDENT_DASHBOARD),
                "log out clears the session");
        Checks.check(root.draft().equipment() == null, "log out clears the draft");

        // administrator: own dashboard, no student wizard, Enter key submits, username
        // is trimmed
        username.setText("  admin01 ");
        password.setText("DemoA01!");
        password.postActionEvent();
        Checks.check(root.currentScreen() == Screen.ADMIN_DASHBOARD,
                "admin is routed to the admin dashboard (Enter key, trimmed)");
        Checks.check(hasLabel(root, "王管理 / A001"), "admin dashboard shows name and admin id");
        for (Screen screen : new Screen[] { Screen.STUDENT_DASHBOARD, Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW,
                Screen.RECEIPT }) {
            Checks.throwsType(SecurityException.class, () -> root.navigate(screen),
                    "admin cannot open " + screen.name());
        }
        Checks.throwsType(SecurityException.class, root::beginRequest, "admin cannot begin a request");
        button(root, "Log Out").doClick();

        // switching role through a clean session
        Checks.check(root.login("admin02", "DemoA02!") && root.currentScreen() == Screen.ADMIN_DASHBOARD,
                "second administrator");
        root.logout();
        Checks.check(root.login("student02", "DemoS02!") && root.currentScreen() == Screen.STUDENT_DASHBOARD,
                "second student");
        root.logout();
        Checks.check(!root.login("admin01", "DemoS01!") && root.currentScreen() == Screen.LOGIN,
                "mixed credentials rejected");
    }

    // ---------------------------------------------------------------- Step 1
    // through the real controls

    private static void equipmentScreenRules() {
        DemoData.reset();
        RootPanel root = new RootPanel();
        Checks.check(root.login("student01", "DemoS01!"), "student login");
        root.beginRequest();
        Checks.check(root.currentScreen() == Screen.EQUIPMENT, "begin request opens Step 1");

        EquipmentStepPanel step = (EquipmentStepPanel) one(root, EquipmentStepPanel.class);
        List<JComboBox<?>> boxes = combos(step);
        Checks.check(boxes.size() == 2, "Step 1 has exactly a location and an equipment selector");
        JComboBox<?> location = boxes.get(0), equipment = boxes.get(1);
        Checks.check(!location.isEditable() && !equipment.isEditable(), "equipment cannot be typed in freely (BR01)");
        Checks.check(items(location).equals(List.of("A101", "A102", "B201")), "three fixed locations");
        Checks.check("A101".equals(location.getSelectedItem()), "first location preselected");
        Checks.check(items(equipment).equals(List.of("EQ-A101-P01 — 教學投影機", "EQ-A101-AC01 — 分離式冷氣")),
                "only the selected location's equipment is listed");
        Checks.check(equipment.getSelectedItem() == null && root.draft().equipment() == null,
                "nothing selected initially");
        Checks.check(detailsText(step).contains("Select equipment"), "empty selection shows a prompt, not details");

        // Next is blocked without equipment
        button(step, "Next").doClick();
        Checks.check(root.currentScreen() == Screen.EQUIPMENT, "Next is blocked while no equipment is selected");

        // selecting shows all four details and binds the draft to the shared object
        equipment.setSelectedIndex(1);
        Equipment ac = Equipment.queryEquipment("A101").get(1);
        Checks.check(root.draft().equipment() == ac, "draft holds the shared Equipment object");
        String details = detailsText(step);
        Checks.check(details.contains("EQ-A101-AC01") && details.contains("分離式冷氣")
                && details.contains("AIR_CONDITIONER") && details.contains("A101"), "four equipment details displayed");

        // changing the location clears the no-longer-matching selection
        location.setSelectedItem("B201");
        Checks.check(items(equipment).equals(List.of("EQ-B201-N01 — 無線網路基地台", "EQ-B201-P01 — 教學投影機")),
                "B201 list replaces the A101 list");
        Checks.check(equipment.getSelectedItem() == null && root.draft().equipment() == null,
                "location change clears the old selection (AC02)");
        button(step, "Next").doClick();
        Checks.check(root.currentScreen() == Screen.EQUIPMENT, "Next blocked again after the location change");

        // valid choice proceeds and survives Back
        equipment.setSelectedIndex(0);
        Equipment ap = Equipment.queryEquipment("B201").getFirst();
        button(step, "Next").doClick();
        Checks.check(root.currentScreen() == Screen.DETAILS, "Next with equipment opens Step 2");
        root.navigate(Screen.EQUIPMENT);
        Checks.check("B201".equals(location.getSelectedItem()) && equipment.getSelectedItem() == ap
                && root.draft().equipment() == ap, "Back keeps location and equipment");
        Checks.check(detailsText(step).contains("EQ-B201-N01"), "Back re-displays the details");

        // a new request starts clean
        root.logout();
        Checks.check(root.login("student01", "DemoS01!"), "login again");
        root.beginRequest();
        Checks.check(root.draft().equipment() == null && equipment.getSelectedItem() == null,
                "new request starts without equipment");
        Checks.check("A101".equals(location.getSelectedItem()), "new request starts at the first location");
        root.logout();
    }

    // ---------------------------------------------------------------- helpers

    private static void onEdt(Runnable body) throws Exception {
        try {
            SwingUtilities.invokeAndWait(body);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Error error)
                throw error;
            if (ex.getCause() instanceof RuntimeException runtime)
                throw runtime;
            throw ex;
        }
    }

    private static JTextField usernameField(Container root) {
        return descendants(root).stream().filter(c -> c instanceof JTextField && !(c instanceof JPasswordField))
                .map(c -> (JTextField) c).filter(AuthEquipmentTest::insideLogin).findFirst().orElseThrow();
    }

    private static boolean insideLogin(Component component) {
        for (Component c = component; c != null; c = c.getParent())
            if (c instanceof LoginPanel)
                return true;
        return false;
    }

    private static Component one(Container root, Class<?> type) {
        return descendants(root).stream().filter(type::isInstance).findFirst().orElseThrow();
    }

    private static JButton button(Container root, String text) {
        return descendants(root).stream().filter(c -> c instanceof JButton b && b.getText().equals(text))
                .map(c -> (JButton) c).findFirst().orElseThrow();
    }

    private static boolean hasLabel(Container root, String text) {
        return descendants(root).stream().anyMatch(c -> c instanceof JLabel l && text.equals(l.getText()));
    }

    private static List<JComboBox<?>> combos(Container root) {
        List<JComboBox<?>> result = new ArrayList<>();
        for (Component c : descendants(root))
            if (c instanceof JComboBox<?> box)
                result.add(box);
        return result;
    }

    private static List<String> items(JComboBox<?> box) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < box.getItemCount(); i++)
            result.add(String.valueOf(box.getItemAt(i)));
        return result;
    }

    private static String detailsText(Container step) {
        return descendants(step).stream().filter(c -> c instanceof JTextArea).map(c -> ((JTextArea) c).getText())
                .findFirst().orElseThrow();
    }

    private static List<Component> descendants(Container root) {
        List<Component> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            result.add(child);
            if (child instanceof Container container)
                result.addAll(descendants(container));
        }
        return result;
    }
}
