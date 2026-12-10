package edu.campus.maintenance.ui;

import java.awt.*;
import javax.swing.*;

public final class CampusStyle {
    public static final Color PAPER = new Color(0xF6F3EB);
    public static final Color INK = new Color(0x252F26);
    public static final Color MUTED = new Color(0x596358);
    public static final Color RULE = new Color(0xB6BBAE);
    public static final Color SAGE = new Color(0xE4E8DD);
    public static final Color OLIVE = new Color(0x3C513B);

    private CampusStyle() { }

    public static JPanel masthead() {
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
        JLabel brand = new JLabel("Campus Maintenance");
        brand.setForeground(INK);
        brand.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        brand.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, RULE),
                BorderFactory.createEmptyBorder(0, 14, 0, 0)));
        bar.add(brand);
        return bar;
    }

    public static void styleButton(JButton button, boolean highlighted) {
        button.setBackground(highlighted ? OLIVE : PAPER);
        button.setForeground(highlighted ? Color.WHITE : INK);
        button.setFont(button.getFont().deriveFont(highlighted ? Font.BOLD : Font.PLAIN, 14f));
        button.setMargin(new Insets(5, 12, 5, 12));
    }
}
