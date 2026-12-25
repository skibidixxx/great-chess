package greatchess.ui;

import greatchess.bot.PlayerType;
import greatchess.model.Square;
import greatchess.ui.Fakes.ManualExecutor;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Главная панель собирается и рисуется без экрана, щелчки по доске доходят до партии. */
class GamePanelTest {

    private final ManualExecutor executor = new ManualExecutor();
    private final GamePanel panel = new GamePanel(view -> Fakes.session(view, executor));

    GamePanelTest() {
        panel.setSize(960, 660);
        Fakes.layout(panel);
    }

    private void click(String square) {
        BoardPanel board = panel.board();
        Point corner = board.cornerOf(Square.parse(square));
        int half = board.squareSize() / 2;
        board.dispatchEvent(new MouseEvent(board, MouseEvent.MOUSE_PRESSED, 0, 0,
                corner.x + half, corner.y + half, 1, false, MouseEvent.BUTTON1));
    }

    @Test
    void paintsWithoutErrors() {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        assertTrue(panel.board().getWidth() > 400, "доска получила место: " + panel.board().getWidth());
        assertEquals("Ход белых (человек)", panel.statusText());
    }

    @Test
    void mouseMovesArePlayedAndLogged() {
        panel.session().newGame(Fakes.settings(PlayerType.HUMAN, PlayerType.RANDOM, 7));
        click("e3");
        assertEquals(Square.parse("e3"), panel.board().selected());
        click("e4");
        executor.runNext();
        assertTrue(panel.logText().startsWith("1. белые: пешка e3-e4"), panel.logText());
        assertTrue(panel.logText().contains("1... чёрные:"), panel.logText());
        assertEquals("Ход белых (человек)", panel.statusText());
        assertEquals(2, panel.session().game().moves().size());
    }

    @Test
    void menuBarHasAllMenus() {
        var bar = panel.createMenuBar();
        assertTrue(bar.getMenuCount() >= 4);
        assertEquals("Партия", bar.getMenu(0).getText());
        assertEquals("Справка", bar.getMenu(bar.getMenuCount() - 1).getText());
    }

    @Test
    void newGameDialogRoundTripsSettings() {
        GameSettings expected = Fakes.settings(PlayerType.RANDOM, PlayerType.HUMAN, 99);
        NewGameDialog dialog = new NewGameDialog(expected);
        dialog.form();
        assertEquals(expected, dialog.settings());
        assertFalse(GameSettings.defaults().equals(expected));
    }
}
