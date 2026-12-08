package edu.campus.maintenance.ui.dialog;

import java.awt.*;
import javax.swing.JOptionPane;

public final class CancelConfirmationDialog {
    private CancelConfirmationDialog() { }
    public static boolean confirm(Component owner) {
        if (GraphicsEnvironment.isHeadless()) return false;
        Object[] choices = {"Continue Editing", "Confirm Cancellation"};
        return JOptionPane.showOptionDialog(owner, "是否確認放棄尚未提交的草稿？",
                "Cancel Confirmation Dialog", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]) == 1;
    }
}
