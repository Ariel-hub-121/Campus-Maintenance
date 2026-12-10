package edu.campus.maintenance.ui.screen;

import edu.campus.maintenance.ui.UiSupport;
import java.awt.*;
import java.util.Arrays;
import java.util.function.BiConsumer;
import javax.swing.*;

public final class LoginPanel extends JPanel {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginPanel(BiConsumer<String, String> onLogin) {
        super(new BorderLayout());
        JPanel page = UiSupport.page("Login");
        JPanel fields = new JPanel(new GridLayout(0, 2, 12, 12));
        fields.add(new JLabel("Username"));
        fields.add(username);
        fields.add(new JLabel("Password"));
        fields.add(password);
        fields.add(new JLabel("Fictional demo accounts"));
        fields.add(new JLabel("student01 / student02 / admin01 / admin02 — see README"));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(fields, BorderLayout.NORTH);
        page.add(holder, BorderLayout.CENTER);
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
        page.add(UiSupport.buttons(UiSupport.button("Log In", submit)), BorderLayout.SOUTH);
        add(page);
    }

    public void clear() {
        username.setText("");
        password.setText("");
    }
}
