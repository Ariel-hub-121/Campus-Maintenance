package edu.campus.maintenance.support;

import edu.campus.maintenance.domain.Equipment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class DetailsRules {
    private DetailsRules() {
    }

    public static boolean validateRequiredFields(
            Equipment equipment, String category, String description) {
        return equipment != null
            && !equipment.getEquipmentId().isBlank()
            && category != null
            && IssueCategories.VALUES.contains(category)
            && description != null
            && !description.isBlank();
    }

    public static boolean validatePhoto(String photoPath) {
        // 照片是選填，沒有附照片可以繼續。
        if (photoPath == null || photoPath.isBlank()) {
            return true;
        }

        try {
            Path path = Path.of(photoPath);
            if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
                return false;
            }

            String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
            String expectedFormat;
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                expectedFormat = "JPEG";
            } else if (name.endsWith(".png")) {
                expectedFormat = "PNG";
            } else {
                return false;
            }

            try (ImageInputStream input = ImageIO.createImageInputStream(path.toFile())) {
                if (input == null) {
                    return false;
                }

                // Reader 根據檔案內容辨識格式，可以擋下改副檔名的假圖。
                Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) {
                    return false;
                }

                ImageReader reader = readers.next();
                try {
                    if (!expectedFormat.equalsIgnoreCase(reader.getFormatName())) {
                        return false;
                    }
                    reader.setInput(input);
                    return reader.read(0) != null;
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | InvalidPathException | SecurityException ex) {
            return false;
        }
    }
}