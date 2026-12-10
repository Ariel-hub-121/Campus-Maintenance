package edu.campus.maintenance.ui;

import java.awt.*;
import java.util.function.Consumer;
import java.util.EnumMap;
import javax.swing.*;

/** CardLayout and skeleton screen preview controls, never proof of validation/submission. */
public final class RequestWizardPanel extends JPanel {
    private static final Screen[] STEPS = {Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT};
    private static final String[] STEP_NAMES = {"Equipment", "Details", "Review", "Receipt"};
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final EnumMap<Screen, JPanel> pages = new EnumMap<>(Screen.class);
    private final EnumMap<Screen, JButton> previewButtons = new EnumMap<>(Screen.class);
    public RequestWizardPanel(Consumer<Screen> preview) {
        super(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.add(CampusStyle.masthead(), BorderLayout.NORTH);
        header.add(previewNavigation(preview), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel previewNavigation(Consumer<Screen> preview) {
        JPanel navigation = new JPanel(new GridBagLayout());
        navigation.setBackground(CampusStyle.PAPER);
        navigation.setBorder(BorderFactory.createEmptyBorder(8, 24, 5, 24));
        JLabel previewLabel = new JLabel("UI Preview only");
        previewLabel.setForeground(CampusStyle.MUTED);
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridy = 0;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(0, 0, 0, 18);
        navigation.add(previewLabel, cell);

        for (int index = 0; index < STEPS.length; index++) {
            Screen screen = STEPS[index];
            JButton button = UiSupport.button(STEP_NAMES[index], () -> preview.accept(screen));
            button.setIcon(new StepNumber(Integer.toString(index + 1)));
            button.setIconTextGap(7);
            button.setFont(new Font(Font.SERIF, Font.BOLD, 16));
            button.setContentAreaFilled(false);
            button.setToolTipText("Preview: " + screen);
            button.getAccessibleContext().setAccessibleName("Preview: " + screen);
            styleStep(button, false);
            previewButtons.put(screen, button);
            cell.weightx = 0;
            cell.insets = new Insets(0, 0, 0, 0);
            navigation.add(button, cell);
            if (index < STEPS.length - 1) {
                JSeparator line = new JSeparator();
                line.setForeground(CampusStyle.RULE);
                line.setBackground(CampusStyle.PAPER);
                cell.weightx = 1;
                cell.insets = new Insets(0, 10, 0, 10);
                navigation.add(line, cell);
            }
        }
        return navigation;
    }

    public void addStep(Screen screen, JPanel panel) { pages.put(screen, panel); body.add(panel, screen.name()); }
    public void showStep(Screen screen) {
        if (!pages.containsKey(screen)) throw new IllegalArgumentException("Not a wizard step");
        cards.show(body, screen.name());
        previewButtons.forEach((step, button) -> styleStep(button, step == screen));
    }

    private static void styleStep(JButton button, boolean active) {
        button.setSelected(active);
        button.setForeground(active ? CampusStyle.OLIVE : CampusStyle.INK);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, active ? CampusStyle.OLIVE : CampusStyle.PAPER),
                BorderFactory.createEmptyBorder(3, 4, 3, 4)));
    }

    private record StepNumber(String number) implements Icon {
        private static final int SIZE = 23;

        @Override public int getIconWidth() { return SIZE; }
        @Override public int getIconHeight() { return SIZE; }

        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            boolean active = ((AbstractButton) component).isSelected();
            Graphics2D shape = (Graphics2D) graphics.create();
            shape.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            shape.setColor(active ? CampusStyle.OLIVE : CampusStyle.MUTED);
            if (active) shape.fillOval(x, y, SIZE, SIZE);
            else shape.drawOval(x + 1, y + 1, SIZE - 3, SIZE - 3);
            shape.setColor(active ? Color.WHITE : CampusStyle.INK);
            shape.setFont(component.getFont().deriveFont(Font.PLAIN, 13f));
            FontMetrics metrics = shape.getFontMetrics();
            shape.drawString(number, x + (SIZE - metrics.stringWidth(number)) / 2,
                    y + (SIZE - metrics.getHeight()) / 2 + metrics.getAscent());
            shape.dispose();
        }
    }
}
