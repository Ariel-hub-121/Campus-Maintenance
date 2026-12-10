package edu.campus.maintenance.ui.screen;

import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

final class PhotoPreviewLabel extends JLabel {
    PhotoPreviewLabel() {
        super("No photo selected");
    }

    void bind(String path) {
        if (path == null || path.isBlank()) {
            setIcon(null);
            setText("No photo selected");
        } else if (!showPhoto(new File(path))) {
            setIcon(null);
            setText("Photo unavailable");
        }
    }

    /** Keep the current thumbnail if the replacement cannot be loaded. */
    boolean showPhoto(File file) {
        try {
            var image = ImageIO.read(file);
            if (image == null) return false;

            // Fit within the preview bounds without stretching or enlarging the photo.
            double scale = Math.min(1.0, Math.min(150.0 / image.getWidth(), 95.0 / image.getHeight()));
            int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
            Image thumbnail = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            setIcon(new ImageIcon(thumbnail));
            setText("");
            return true;
        } catch (IOException | SecurityException ex) {
            return false;
        }
    }
}
