package edu.campus.maintenance.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class UiSupport {
    private UiSupport() { }
    public static JPanel page(String title) {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        page.add(heading, BorderLayout.NORTH);
        return page;
    }
    public static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
        return button;
    }
    public static JPanel buttons(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        for (JButton button : buttons) panel.add(button);
        return panel;
    }
    public static void message(Component owner, String title, String text) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println(title + ": " + text);
        } else JOptionPane.showMessageDialog(owner, text, title, JOptionPane.INFORMATION_MESSAGE);
    }
    public static String provided(String value) {
        return value == null || value.isBlank() ? "(not provided)" : value;
    }
}
