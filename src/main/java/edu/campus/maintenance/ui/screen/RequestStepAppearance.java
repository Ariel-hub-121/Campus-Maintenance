package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.ui.CampusStyle;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;

final class RequestStepAppearance {
    static final Color PAPER = CampusStyle.PAPER;
    static final Color INK = CampusStyle.INK;
    static final Color MUTED = CampusStyle.MUTED;
    static final Color RULE = CampusStyle.RULE;
    private static final Color SAGE = CampusStyle.SAGE;

    private RequestStepAppearance() { }

    static JPanel header(String title) {
        JPanel header = stepHeading(title);
        header.add(CampusStyle.masthead(), 0);
        return header;
    }

    static JPanel stepHeading(String title) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel heading = serifLabel(title, 40);
        heading.setBorder(BorderFactory.createEmptyBorder(3, 24, 0, 24));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(heading);
        return header;
    }

    static JPanel content(JComponent... sections) {
        JPanel content = new JPanel(new GridLayout(1, sections.length, 18, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        for (JComponent section : sections) content.add(section);
        return content;
    }

    static JPanel section(String heading, JComponent body) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = serifLabel(heading, 20);
        label.setOpaque(true);
        label.setBackground(SAGE);
        label.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, 11));
        panel.add(label, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    static JPanel photoFrame(JLabel preview) {
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setVerticalAlignment(SwingConstants.CENTER);
        preview.setForeground(MUTED);
        JPanel frame = new JPanel(new BorderLayout());
        frame.setBackground(PAPER);
        frame.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RULE), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        frame.add(preview, BorderLayout.CENTER);
        return frame;
    }

    static JPanel footer(JButton primary, JButton... alternatives) {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24),
                BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RULE),
                        BorderFactory.createEmptyBorder(8, 0, 10, 0))));
        if (alternatives.length > 0) {
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            left.setOpaque(false);
            for (JButton button : alternatives) left.add(button);
            footer.add(left, BorderLayout.WEST);
        }
        footer.add(primary, BorderLayout.EAST);
        return footer;
    }

    static JButton actionButton(String text, Runnable action, boolean primary) {
        JButton button = UiSupport.button(text, action);
        CampusStyle.styleButton(button, primary);
        return button;
    }

    static JPanel topAligned(JComponent content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(content, BorderLayout.NORTH);
        return wrapper;
    }

    static JPanel accountSummary(JLabel identity) {
        identity.setForeground(INK);
        identity.setFont(identity.getFont().deriveFont(Font.PLAIN, 17f));
        identity.setVerticalAlignment(SwingConstants.TOP);
        identity.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
        return section("Signed-in Account", identity);
    }

    static JPanel actionRow(JButton... buttons) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);
        for (JButton button : buttons) actions.add(button);
        return actions;
    }

    static void input(JComponent control) {
        control.setBackground(Color.WHITE);
        control.setForeground(INK);
        control.setFont(control.getFont().deriveFont(Font.PLAIN, 14f));
        if (control instanceof JTextComponent field) field.setMargin(new Insets(5, 7, 5, 7));
    }

    static JScrollPane paperText(JTextArea text) {
        text.setBackground(PAPER);
        text.setForeground(INK);
        text.setFont(text.getFont().deriveFont(Font.PLAIN, 14f));
        text.setMargin(new Insets(12, 12, 12, 12));
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        JScrollPane pane = new JScrollPane(text);
        pane.setBorder(BorderFactory.createLineBorder(RULE));
        return pane;
    }

    static void addField(JPanel form, String caption, JComponent control) {
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridy = form.getComponentCount() / 2;
        cell.anchor = GridBagConstraints.NORTHWEST;
        cell.insets = new Insets(5, 0, 5, 12);
        JLabel label = new JLabel(caption);
        label.setForeground(INK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setLabelFor(control instanceof JScrollPane scroll ? scroll.getViewport().getView() : control);
        cell.gridx = 0;
        form.add(label, cell);
        cell.gridx = 1;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(5, 0, 5, 0);
        form.add(control, cell);
    }

    static JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        return form;
    }

    private static JLabel serifLabel(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SERIF, Font.BOLD, size));
        label.setForeground(INK);
        return label;
    }
}
