package greatchess.ui;

import greatchess.game.Game;
import greatchess.game.Move;
import greatchess.model.Square;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Геометрия доски: клетка под курсором и рисование без экрана. */
class BoardPanelTest {

    private static BoardPanel panel() {
        BoardPanel panel = new BoardPanel();
        panel.setSize(600, 600);
        return panel;
    }

    private static Point center(BoardPanel panel, Square square) {
        Point corner = panel.cornerOf(square);
        int half = panel.squareSize() / 2;
        return new Point(corner.x + half, corner.y + half);
    }

    @Test
    void squareUnderPointIsInverseOfCorner() {
        BoardPanel panel = panel();
        for (Square square : Square.all()) {
            assertEquals(square, panel.squareAt(center(panel, square)));
        }
    }

    @Test
    void flippedBoardPutsBlackAtTheBottom() {
        BoardPanel panel = panel();
        Point a1 = center(panel, Square.parse("a1"));
        panel.setFlipped(true);
        assertEquals(Square.parse("j10"), panel.squareAt(a1));
        for (Square square : Square.all()) {
            assertEquals(square, panel.squareAt(center(panel, square)));
        }
    }

    @Test
    void pointOutsideBoardGivesNull() {
        BoardPanel panel = panel();
        assertNull(panel.squareAt(new Point(0, 0)));
        assertNull(panel.squareAt(new Point(599, 599)));
        assertNull(panel.squareAt(new Point(-5, 300)));
    }

    @Test
    void clickIsReportedAsSquare() {
        BoardPanel panel = panel();
        AtomicReference<Square> clicked = new AtomicReference<>();
        panel.setSquareListener(clicked::set);
        Point e3 = center(panel, Square.parse("e3"));
        panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_PRESSED,
                0, 0, e3.x, e3.y, 1, false, java.awt.event.MouseEvent.BUTTON1));
        assertEquals(Square.parse("e3"), clicked.get());
    }

    @Test
    void emptySquaresHaveBoardColours() {
        BoardPanel panel = panel();
        BufferedImage image = paint(panel);
        Point d5 = center(panel, Square.parse("d5"));
        Point e5 = center(panel, Square.parse("e5"));
        assertEquals(Palette.LIGHT_SQUARE.getRGB(), image.getRGB(d5.x, d5.y));
        assertEquals(Palette.DARK_SQUARE.getRGB(), image.getRGB(e5.x, e5.y));
    }

    @Test
    void highlightsChangeTheSquare() {
        BoardPanel panel = panel();
        panel.setPosition(new Game().board());
        BufferedImage plain = paint(panel);
        panel.setSelected(Square.parse("e3"));
        panel.setTargets(Set.of(Square.parse("e4")));
        panel.setLastMove(new Move(Square.parse("a2"), Square.parse("a3")));
        BufferedImage marked = paint(panel);
        for (String name : new String[] {"e3", "a2", "a3"}) {
            // угол клетки: там нет фигуры, и подсветка видна
            Point corner = panel.cornerOf(Square.parse(name));
            Point p = new Point(corner.x + 3, corner.y + 3);
            assertNotEquals(plain.getRGB(p.x, p.y), marked.getRGB(p.x, p.y), name);
        }
        // точка допустимого хода рисуется в центре пустой клетки
        Point e4 = center(panel, Square.parse("e4"));
        assertNotEquals(plain.getRGB(e4.x, e4.y), marked.getRGB(e4.x, e4.y), "e4");
        Point untouched = center(panel, Square.parse("d5"));
        assertEquals(plain.getRGB(untouched.x, untouched.y), marked.getRGB(untouched.x, untouched.y));
    }

    @Test
    void tooltipNamesThePiece() {
        BoardPanel panel = panel();
        panel.setPosition(new Game().board());
        Point f1 = center(panel, Square.parse("f1"));
        java.awt.event.MouseEvent event = new java.awt.event.MouseEvent(panel,
                java.awt.event.MouseEvent.MOUSE_MOVED, 0, 0, f1.x, f1.y, 0, false);
        assertEquals("Король (белые), f1", panel.getToolTipText(event));
    }

    private static BufferedImage paint(BoardPanel panel) {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        return image;
    }
}
