package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.ui.Screen;
import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;

final class RequestStepAppearance {
    static final Color PAPER = new Color(0xF6F3EB);
    static final Color INK = new Color(0x252F26);
    static final Color MUTED = new Color(0x596358);
    static final Color RULE = new Color(0xB6BBAE);
    private static final Color SAGE = new Color(0xE4E8DD);
    private static final Color OLIVE = new Color(0x3C513B);
    private static final Screen[] STEPS = {Screen.EQUIPMENT, Screen.DETAILS, Screen.REVIEW, Screen.RECEIPT};
    private static final String[] STEP_NAMES = {"Equipment", "Details", "Review", "Receipt"};

    private RequestStepAppearance() { }

    static JPanel header(Screen screen, String title) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(masthead());
        header.add(progress(screen));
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
        button.setBackground(primary ? OLIVE : PAPER);
        button.setForeground(primary ? Color.WHITE : INK);
        button.setFont(button.getFont().deriveFont(primary ? Font.BOLD : Font.PLAIN, 14f));
        button.setMargin(new Insets(5, 12, 5, 12));
        return button;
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

    private static JPanel masthead() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setBackground(SAGE);
        bar.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        bar.add(new JComponent() {
            @Override public Dimension getPreferredSize() {
                return new Dimension(28, 24);
            }

            @Override protected void paintComponent(Graphics graphics) {
                graphics.setColor(OLIVE);
                graphics.fillPolygon(new int[]{2, 14, 26}, new int[]{8, 1, 8}, 3);
                graphics.fillRect(4, 9, 20, 2);
                for (int x = 5; x <= 20; x += 5) graphics.fillRect(x, 12, 3, 8);
                graphics.fillRect(3, 21, 22, 2);
            }
        });
        JLabel brand = serifLabel("Campus Maintenance", 22);
        brand.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, RULE),
                BorderFactory.createEmptyBorder(0, 14, 0, 0)));
        bar.add(brand);
        return bar;
    }

    private static JPanel progress(Screen screen) {
        int current = java.util.Arrays.asList(STEPS).indexOf(screen);
        JPanel steps = new JPanel(new GridBagLayout());
        steps.setAlignmentX(Component.LEFT_ALIGNMENT);
        steps.setOpaque(false);
        steps.setBorder(BorderFactory.createEmptyBorder(7, 58, 3, 58));
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridy = 0;
        cell.fill = GridBagConstraints.HORIZONTAL;
        for (int index = 0; index < STEPS.length; index++) {
            boolean active = index == current;
            boolean upcoming = index > current;
            JPanel step = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 3));
            step.setOpaque(false);
            step.setBorder(active ? BorderFactory.createMatteBorder(0, 0, 2, 0, OLIVE)
                    : BorderFactory.createEmptyBorder(0, 0, 2, 0));
            step.add(marker(index < current ? "✓" : Integer.toString(index + 1), upcoming));
            JLabel name = serifLabel(STEP_NAMES[index], 16);
            if (upcoming) name.setForeground(MUTED);
            step.add(name);
            cell.weightx = 0;
            cell.insets = new Insets(0, 0, 0, 0);
            steps.add(step, cell);
            if (index < STEPS.length - 1) {
                JSeparator line = new JSeparator();
                line.setForeground(RULE);
                line.setBackground(PAPER);
                cell.weightx = 1;
                cell.insets = new Insets(0, 14, 0, 14);
                steps.add(line, cell);
            }
        }
        return steps;
    }

    private static JLabel marker(String text, boolean upcoming) {
        JLabel marker = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D shape = (Graphics2D) graphics.create();
                shape.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                shape.setColor(upcoming ? MUTED : OLIVE);
                if (upcoming) shape.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                else shape.fillOval(0, 0, getWidth(), getHeight());
                shape.dispose();
                super.paintComponent(graphics);
            }
        };
        marker.setPreferredSize(new Dimension(23, 23));
        marker.setForeground(upcoming ? MUTED : Color.WHITE);
        return marker;
    }
}
