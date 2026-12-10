package edu.campus.maintenance.ui.dialog;

import edu.campus.maintenance.ui.UiSupport;
import java.awt.Component;

/** Displays required-field validation warning while keeping the Boolean domain signature unchanged. */
public final class RequiredFieldsDialog {
    private RequiredFieldsDialog() { }
    public static void show(Component owner) {
        UiSupport.message(owner, "Required Fields Warning",
                "請檢查 Equipment、Issue Category 與非空白 Description。其他輸入保留。");
    }
}
