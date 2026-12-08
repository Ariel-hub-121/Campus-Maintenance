package edu.campus.maintenance.ui.dialog;

import edu.campus.maintenance.ui.UiSupport;
import java.awt.Component;

public final class InvalidPhotoDialog {
    private InvalidPhotoDialog() { }
    public static void show(Component owner) {
        UiSupport.message(owner, "Invalid Photo Format Warning",
                "照片須為可讀、可解碼的 JPG / JPEG / PNG。請重新選擇或移除，其他輸入保留。");
    }
}
