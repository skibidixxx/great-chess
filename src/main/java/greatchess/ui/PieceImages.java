package greatchess.ui;

import greatchess.model.Color;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Картинки фигур: PNG с прозрачным фоном из ресурсов {@code /pieces/<цвет>_<фигура>.png}.
 * Исходники 256x256; под каждый размер клетки картинка масштабируется один раз и кэшируется,
 * поэтому перерисовка доски не делает лишней работы.
 */
final class PieceImages {

    /** Сторона исходной картинки в пикселях. */
    static final int SOURCE_SIZE = 256;
    /** Доля клетки, которую занимает фигура. */
    private static final double FILL = 0.92;

    private static final Map<Color, Map<PieceType, BufferedImage>> SOURCES = new EnumMap<>(Color.class);
    private static final Map<Integer, Map<Color, Map<PieceType, Image>>> SCALED = new HashMap<>();

    private PieceImages() {
    }

    /**
     * Имя ресурса с картинкой фигуры.
     *
     * @param color цвет
     * @param type  вид фигуры
     * @return путь внутри jar, например {@code /pieces/white_war_machine.png}
     */
    static String resourceName(Color color, PieceType type) {
        return "/pieces/" + color.name().toLowerCase(Locale.ROOT) + "_" + type.name().toLowerCase(Locale.ROOT) + ".png";
    }

    /**
     * Исходная картинка фигуры.
     *
     * @param color цвет
     * @param type  вид фигуры
     * @return картинка 256x256 с прозрачным фоном
     * @throws IllegalStateException если ресурса нет в jar
     */
    static synchronized BufferedImage source(Color color, PieceType type) {
        return SOURCES.computeIfAbsent(color, c -> new EnumMap<>(PieceType.class))
                .computeIfAbsent(type, t -> load(resourceName(color, t)));
    }

    private static BufferedImage load(String name) {
        try (InputStream in = PieceImages.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("нет картинки фигуры " + name);
            }
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                throw new IllegalStateException("не удалось прочитать картинку " + name);
            }
            return image;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Картинка фигуры, уменьшенная до стороны {@code side} (сглаженно) и закэшированная.
     *
     * @param color цвет
     * @param type  вид фигуры
     * @param side  сторона в пикселях
     * @return картинка
     */
    static synchronized Image scaled(Color color, PieceType type, int side) {
        return SCALED.computeIfAbsent(side, s -> new EnumMap<>(Color.class))
                .computeIfAbsent(color, c -> new EnumMap<>(PieceType.class))
                .computeIfAbsent(type, t -> {
                    BufferedImage original = source(color, t);
                    if (side == original.getWidth()) {
                        return original;
                    }
                    Image smooth = original.getScaledInstance(side, side, Image.SCALE_SMOOTH);
                    // переводим в BufferedImage, чтобы рисование не ждало асинхронной загрузки
                    BufferedImage copy = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = copy.createGraphics();
                    g.drawImage(smooth, 0, 0, null);
                    g.dispose();
                    return copy;
                });
    }

    /**
     * Рисует фигуру в квадрате с левым верхним углом (x, y) и стороной size.
     *
     * @param g     куда рисовать
     * @param piece фигура
     * @param x     левый край клетки
     * @param y     верхний край клетки
     * @param size  сторона клетки в пикселях
     */
    static void paint(Graphics2D g, Piece piece, int x, int y, int size) {
        int side = Math.max(1, (int) Math.round(size * FILL));
        int offset = (size - side) / 2;
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(scaled(piece.color(), piece.type(), side), x + offset, y + offset, null);
        if (old != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        }
    }
}
