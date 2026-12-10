package edu.campus.maintenance.test;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.support.DetailsRules;
import edu.campus.maintenance.support.IssueCategories;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class DetailsRulesTest {
    private DetailsRulesTest() { }

    public static void run() throws IOException {
        testRequiredFields();
        testPhotoValidation();
    }

    private static void testRequiredFields() {
        Equipment projector = new Equipment("EQ01", "Projector", "AV", "A101");
        Equipment blankId = new Equipment("  ", "Projector", "AV", "A101");
        String category = IssueCategories.ELECTRICAL;
        String description = "Projector will not turn on";

        for (String allowedCategory : IssueCategories.VALUES) {
            Checks.check(
                    DetailsRules.validateRequiredFields(projector, allowedCategory, description),
                    "A valid request should pass for category " + allowedCategory);
        }

        Checks.check(!DetailsRules.validateRequiredFields(null, category, description),
                "Missing equipment should fail");
        Checks.check(!DetailsRules.validateRequiredFields(blankId, category, description),
                "Blank equipment ID should fail");
        Checks.check(!DetailsRules.validateRequiredFields(projector, null, description),
                "Null category should fail");
        Checks.check(!DetailsRules.validateRequiredFields(projector, "", description),
                "Missing category should fail");
        Checks.check(!DetailsRules.validateRequiredFields(projector, "UNKNOWN", description),
                "Unknown category should fail");
        Checks.check(!DetailsRules.validateRequiredFields(projector, category, null),
                "Null description should fail");
        Checks.check(!DetailsRules.validateRequiredFields(projector, category, " \t\n "),
                "Whitespace-only description should fail");
    }

    private static void testPhotoValidation() throws IOException {
        Checks.check(DetailsRules.validatePhoto(""), "Photo should be optional");

        Path directory = Files.createTempDirectory("campus-details-test-");
        Path png = directory.resolve("photo.PNG");
        Path jpg = directory.resolve("photo.jpg");
        Path jpeg = directory.resolve("photo.JpEg");
        Path disguised = directory.resolve("fake.jpg");
        Path damaged = directory.resolve("damaged.png");
        Path gif = directory.resolve("photo.gif");

        try {
            BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
            ImageIO.write(image, "png", png.toFile());
            ImageIO.write(image, "jpeg", jpg.toFile());
            Files.copy(jpg, jpeg);
            ImageIO.write(image, "gif", gif.toFile());
            Files.writeString(disguised, "This is a text file.");

            // 保留 PNG 檔頭，但截掉影像資料，模擬損毀的照片。
            byte[] pngBytes = Files.readAllBytes(png);
            Files.write(damaged, java.util.Arrays.copyOf(pngBytes, 16));

            Checks.check(DetailsRules.validatePhoto(png.toString()),
                    "Valid uppercase .PNG should pass");
            Checks.check(DetailsRules.validatePhoto(jpg.toString()),
                    "Valid .jpg should pass");
            Checks.check(DetailsRules.validatePhoto(jpeg.toString()),
                    "Valid mixed-case .JpEg should pass");
            Checks.check(!DetailsRules.validatePhoto(disguised.toString()),
                    "Text renamed to .jpg should fail");
            Checks.check(!DetailsRules.validatePhoto(damaged.toString()),
                    "Truncated PNG should fail");
            Checks.check(!DetailsRules.validatePhoto(gif.toString()),
                    "GIF should fail even though it is a readable image");

            // 模擬學生已選好照片，但在下一步或最終確認前刪除了原檔。
            Files.delete(png);
            Checks.check(!DetailsRules.validatePhoto(png.toString()),
                    "Previously valid photo should fail after its file is deleted");
        } finally {
            for (Path file : new Path[] {png, jpg, jpeg, disguised, damaged, gif}) {
                Files.deleteIfExists(file);
            }
            Files.deleteIfExists(directory);
        }
    }
}