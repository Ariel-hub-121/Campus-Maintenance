package edu.campus.maintenance.ui.screen;

import java.awt.*;
import java.util.Arrays;
import java.util.function.BiConsumer;
import javax.swing.*;

import static edu.campus.maintenance.ui.screen.RequestStepAppearance.*;

public final class LoginPanel extends JPanel {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginPanel(BiConsumer<String, String> onLogin) {
        super(new BorderLayout(0, 14));
        setBackground(PAPER);
        add(header("Login"), BorderLayout.NORTH);
        input(username);
        input(password);
        JPanel fields = form();
        addField(fields, "Username", username);
        addField(fields, "Password", password);

        JLabel accounts = new JLabel("<html>student01 / student02<br>admin01 / admin02 — see README</html>");
        accounts.setForeground(MUTED);
        accounts.setFont(accounts.getFont().deriveFont(Font.PLAIN, 14f));
        accounts.setVerticalAlignment(SwingConstants.TOP);
        accounts.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        Runnable submit = () -> {
            char[] secret = password.getPassword();
            // Account names never contain spaces; trimming avoids a confusing "wrong
            // password" on a stray blank.
            try {
                onLogin.accept(username.getText().trim(), new String(secret));
            } finally {
                Arrays.fill(secret, '\0');
                password.setText("");
            }
        };
        username.addActionListener(e -> password.requestFocusInWindow()); // Enter: move on to the password
        password.addActionListener(e -> submit.run()); // Enter: log in
        JPanel credentials = new JPanel(new BorderLayout());
        credentials.setOpaque(false);
        credentials.add(fields, BorderLayout.NORTH);
        credentials.add(actionRow(actionButton("Log In", submit, true)), BorderLayout.SOUTH);
        add(topAligned(content(section("Sign In", credentials),
                section("Fictional demo accounts", accounts))), BorderLayout.CENTER);
    }

    public void clear() {
        username.setText("");
        password.setText("");
    }
}
