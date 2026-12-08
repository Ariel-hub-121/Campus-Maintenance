package edu.campus.maintenance.app;

import edu.campus.maintenance.demo.DemoData;
import edu.campus.maintenance.infrastructure.MemoryStore;
import edu.campus.maintenance.ui.*;
import java.awt.*;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class Main {
    private Main() { }
    public static void main(String[] args) throws Exception {
        DemoData.reset();
        if (args.length > 0 && args[0].equals("--check")) {
            System.out.printf("BOOT_OK users=%d equipment=%d requests=%d%n", MemoryStore.shared().users().size(),
                    MemoryStore.shared().equipment().size(), MemoryStore.shared().requests().size()); return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("GUI unavailable. Use --check or scripts/test for headless verification.");
            System.exit(2);
        }
        boolean smoke = args.length > 0 && args[0].equals("--smoke-ui");
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame(); frame.setVisible(true);
            if (!smoke) return;
            try {
                RootPanel root = frame.root();
                if (!root.login("student01", "DemoS01!")) throw new IllegalStateException("Demo login failed");
                root.beginRequest();
                for (Screen screen : new Screen[]{Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT}) root.navigate(screen);
                root.logout();
                for (String account : new String[]{"admin01", "admin02"}) {
                    if (!root.login(account, account.equals("admin01") ? "DemoA01!" : "DemoA02!")) throw new IllegalStateException("Admin login failed");
                    root.navigate(Screen.NOTIFICATIONS); root.navigate(Screen.PENDING); root.logout();
                }
                root.login("student01", "DemoS01!"); root.beginRequest(); root.navigate(Screen.DETAILS);
                Timer timer = new Timer(1200, event -> {
                    try {
                        if (!frame.isShowing()) throw new IllegalStateException("Window is not showing");
                        if (MemoryStore.shared().requests().size() != 7) throw new IllegalStateException("Unexpected request mutation");
                        if (MemoryStore.shared().users().stream().filter(u -> u instanceof edu.campus.maintenance.domain.Administrator)
                                .map(u -> (edu.campus.maintenance.domain.Administrator)u)
                                .anyMatch(a -> !a.getNotifications().isEmpty())) throw new IllegalStateException("Unexpected notification");
                        if (args.length > 1) {
                            var image = new java.awt.image.BufferedImage(frame.getWidth(), frame.getHeight(),
                                    java.awt.image.BufferedImage.TYPE_INT_RGB);
                            Graphics2D graphics = image.createGraphics(); frame.paintAll(graphics); graphics.dispose();
                            ImageIO.write(image, "png", Path.of(args[1]).toFile());
                        }
                        System.out.println("GUI_SMOKE_OK visible=" + frame.isShowing() + " screens=9 no_request_created=true");
                    } catch (Exception ex) { throw new IllegalStateException(ex); }
                    finally { frame.dispose(); }
                }); timer.setRepeats(false); timer.start();
            } catch (RuntimeException ex) { frame.dispose(); throw ex; }
        });
    }
}
