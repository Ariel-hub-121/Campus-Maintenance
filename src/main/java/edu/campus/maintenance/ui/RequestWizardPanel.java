package edu.campus.maintenance.ui;

import java.awt.*;
import java.util.EnumMap;
import javax.swing.*;

/** CardLayout and skeleton screen preview controls, never proof of validation/submission. */
public final class RequestWizardPanel extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final EnumMap<Screen, JPanel> pages = new EnumMap<>(Screen.class);
    public RequestWizardPanel(java.util.function.Consumer<Screen> preview) {
        super(new BorderLayout());
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigation.add(new JLabel("UI Preview only:"));
        for (Screen screen : new Screen[]{Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT}) {
            navigation.add(UiSupport.button(screen.toString(), () -> preview.accept(screen)));
        }
        add(navigation, BorderLayout.NORTH); add(body);
    }
    public void addStep(Screen screen, JPanel panel) { pages.put(screen, panel); body.add(panel, screen.name()); }
    public void showStep(Screen screen) {
        if (!pages.containsKey(screen)) throw new IllegalArgumentException("Not a wizard step");
        cards.show(body, screen.name());
    }
}
