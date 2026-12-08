package edu.campus.maintenance.ui;

import javax.swing.*;

public final class MainFrame extends JFrame {
    private final RootPanel root = new RootPanel();
    public MainFrame() {
        super("Campus Maintenance System — Skeleton");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(root); setSize(1180, 730); setMinimumSize(new java.awt.Dimension(980, 650));
        setLocationRelativeTo(null);
    }
    public RootPanel root() { return root; }
}
