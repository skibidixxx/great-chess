package greatchess.ui;

import greatchess.model.Color;
import greatchess.model.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Для каждой фигуры обоих цветов в jar есть картинка, и она рисуется. */
class PieceImagesTest {

    @Test
    void everyPieceHasAnImageWithTransparentBackground() {
        for (PieceType type : PieceType.values()) {
            for (Color color : Color.values()) {
                BufferedImage image = PieceImages.source(color, type);
                assertEquals(PieceImages.SOURCE_SIZE, image.getWidth(), type + " " + color);
                assertEquals(PieceImages.SOURCE_SIZE, image.getHeight(), type + " " + color);
                assertEquals(0, (image.getRGB(0, 0) >>> 24), "угол должен быть прозрачным: " + type + " " + color);
                assertTrue(opaquePixels(image) > image.getWidth() * image.getHeight() / 20, "фигура видна: " + type);
            }
        }
    }

    @Test
    void resourceNamesFollowTheConvention() {
        assertEquals("/pieces/white_war_machine.png", PieceImages.resourceName(Color.WHITE, PieceType.WAR_MACHINE));
        assertEquals("/pieces/black_king.png", PieceImages.resourceName(Color.BLACK, PieceType.KING));
    }

    @Test
    void scaledImagesAreCached() {
        Image first = PieceImages.scaled(Color.WHITE, PieceType.KNIGHT, 48);
        Image second = PieceImages.scaled(Color.WHITE, PieceType.KNIGHT, 48);
        assertSame(first, second);
        assertEquals(48, first.getWidth(null));
    }

    @Test
    void paintingLeavesAMarkAndColorsDiffer() {
        BufferedImage white = paint(PieceType.KING, Color.WHITE);
        BufferedImage black = paint(PieceType.KING, Color.BLACK);
        int x = 32;
        int y = 44;
        assertTrue(opaquePixels(white) > 200);
        assertNotEquals(white.getRGB(x, y), black.getRGB(x, y));
    }

    private static BufferedImage paint(PieceType type, Color color) {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        PieceImages.paint(g, type.create(color), 0, 0, 64);
        g.dispose();
        return image;
    }

    private static int opaquePixels(BufferedImage image) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 128) {
                    count++;
                }
            }
        }
        return count;
    }
}
