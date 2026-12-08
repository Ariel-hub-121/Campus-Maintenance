package edu.campus.maintenance.ui.dialog;

import java.awt.*;
import javax.swing.JOptionPane;

/** BR06 authorization is pending: only a Boolean warning, no counts or grouped data. */
public final class DuplicateRequestDialog {
    private DuplicateRequestDialog() { }
    public static boolean submitAnyway(Component owner) {
        if (GraphicsEnvironment.isHeadless()) return false;
        Object[] choices = {"Return to Modify", "Submit Anyway"};
        return JOptionPane.showOptionDialog(owner,
                "同設備存在未結案。匿名分組摘要授權待確認，目前不顯示總數或摘要。",
                "Duplicate Request Warning", JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, choices, choices[0]) == 1;
    }
}
