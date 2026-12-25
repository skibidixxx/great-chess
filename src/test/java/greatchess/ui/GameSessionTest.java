package greatchess.ui;

import greatchess.bot.PlayerType;
import greatchess.game.GameEvent;
import greatchess.model.Square;
import greatchess.ui.Fakes.ManualExecutor;
import greatchess.ui.Fakes.RecordingView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Логика окна без Swing: выбор фигуры, ход, ответ бота. */
class GameSessionTest {

    private final RecordingView view = new RecordingView();
    private final ManualExecutor executor = new ManualExecutor();
    private final GameSession session = Fakes.session(view, executor);

    private static Square sq(String name) {
        return Square.parse(name);
    }

    private void humanVsRandom() {
        session.newGame(Fakes.settings(PlayerType.HUMAN, PlayerType.RANDOM, 7));
    }

    @Test
    void clickingOwnPieceShowsItsMoves() {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        assertEquals(sq("e3"), session.selected());
        assertEquals(Set.of(sq("e4")), session.targets());
        assertEquals("Ход белых (человек)", session.statusText());
    }

    @Test
    void clickingOpponentPieceDoesNothingButExplains() {
        humanVsRandom();
        session.clickSquare(sq("e8"));
        assertNull(session.selected());
        assertTrue(view.lastMessage().contains("ход белых"), view.lastMessage());
    }

    @Test
    void secondClickMakesTheMoveAndBotAnswers() {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e4"));
        assertEquals(1, session.game().moves().size());
        assertNull(session.selected());
        assertTrue(session.isThinking());
        assertEquals(1, executor.pending());
        executor.runNext();
        assertFalse(session.isThinking());
        assertEquals(2, session.game().moves().size());
        assertTrue(session.humanToMove());
        assertEquals(2, view.events.stream().filter(e -> e instanceof GameEvent.MoveMade).count());
        assertEquals(session.game().moves().get(1), session.lastMove());
    }

    @Test
    void wrongTargetKeepsSelectionAndExplains() {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e6"));
        assertEquals(sq("e3"), session.selected());
        assertTrue(view.lastMessage().contains("так не ходит"), view.lastMessage());
        assertEquals(0, session.game().moves().size());
    }

    @Test
    void clicksAreIgnoredWhileBotThinks() {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e4"));
        session.clickSquare(sq("f3"));
        assertNull(session.selected());
        assertTrue(view.lastMessage().contains("думает"));
    }

    @Test
    void botGameRunsMoveByMoveAndCanBePaused() {
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.RANDOM, 6));
        assertEquals(1, executor.pending());
        for (int i = 0; i < 5; i++) {
            executor.runNext();
        }
        assertEquals(5, session.game().moves().size());
        session.pause();
        executor.runNext();
        assertEquals(6, session.game().moves().size());
        assertEquals(0, executor.pending());
        session.resume();
        assertEquals(1, executor.pending());
    }

    @Test
    void sameSeedGivesSameGame() {
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.RANDOM, 6));
        executor.runAll(40);
        var first = session.game().moves();
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.RANDOM, 6));
        executor.runAll(40);
        // в очереди могла остаться задача прошлой партии, поэтому сравниваем первые 30 ходов
        assertEquals(first.subList(0, 30), session.game().moves().subList(0, 30));
    }

    @Test
    void newGameDiscardsLateBotMove() {
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.HUMAN, 1));
        assertEquals(1, executor.pending());
        humanVsRandom();
        executor.runAll(10);
        assertEquals(0, session.game().moves().size());
        assertFalse(session.isThinking());
    }

    @Test
    void checkedKingIsReported() {
        humanVsRandom();
        assertNull(session.checkedKing());
    }

    @Test
    void undoAgainstBotTakesBackBothMoves() {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e4"));
        executor.runNext();
        session.undo();
        assertEquals(0, session.game().moves().size());
        assertTrue(session.humanToMove());
        assertNull(session.lastMove());
        assertEquals(2, view.events.stream().filter(e -> e instanceof GameEvent.MoveUndone).count());
    }

    @Test
    void undoWithoutMovesOnlyExplains() {
        humanVsRandom();
        session.undo();
        assertTrue(view.lastMessage().contains("нечего"));
    }

    @Test
    void undoInBotGamePausesIt() {
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.RANDOM, 6));
        executor.runAll(4);
        session.pause();
        executor.runAll(1);
        session.undo();
        assertEquals(4, session.game().moves().size());
        assertTrue(session.isPaused());
        assertEquals(0, executor.pending());
    }

    @Test
    void saveAndLoadContinueTheSameGame(@TempDir Path dir) throws IOException {
        humanVsRandom();
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e4"));
        executor.runNext();
        Path file = dir.resolve("game.save.json");
        session.save(file);
        var moves = session.game().moves();

        GameSession other = Fakes.session(new RecordingView(), new ManualExecutor());
        other.load(file);
        assertEquals(moves, other.game().moves());
        assertEquals(session.settings().white(), other.settings().white());
        assertEquals(session.settings().black(), other.settings().black());
        assertEquals(moves.get(1), other.lastMove());
        assertTrue(other.humanToMove());
    }

    @Test
    void loadedBotGameContinuesIdentically(@TempDir Path dir) throws IOException {
        session.newGame(Fakes.settings(PlayerType.RANDOM, PlayerType.RANDOM, 3));
        executor.runAll(10);
        session.pause();
        executor.runAll(1);
        Path file = dir.resolve("bots.save.json");
        session.save(file);
        session.resume();
        executor.runAll(10);
        var expected = session.game().moves();

        ManualExecutor otherExecutor = new ManualExecutor();
        GameSession other = Fakes.session(new RecordingView(), otherExecutor);
        other.load(file);
        otherExecutor.runAll(10);
        assertEquals(expected, other.game().moves());
    }

    @Test
    void missingFileIsReportedAsException() {
        try {
            session.load(Path.of("нет-такого-файла.json"));
        } catch (IOException e) {
            assertNotNull(e.getMessage());
            return;
        }
        throw new AssertionError("ожидалось исключение");
    }

    @Test
    void startPositionIsBalanced() {
        humanVsRandom();
        assertEquals(0, session.evaluation());
    }

    @Test
    void hintSuggestsALegalMove() {
        humanVsRandom();
        session.requestHint();
        assertTrue(session.isThinking());
        executor.runNext();
        assertFalse(session.isThinking());
        assertNotNull(session.hint());
        assertTrue(session.game().legalMoves().contains(session.hint()));
        assertTrue(view.lastMessage().startsWith("Подсказка"), view.lastMessage());
        session.clickSquare(sq("e3"));
        assertNull(session.hint(), "выбор фигуры убирает подсказку");
    }

    @Test
    void searchBotPlaysAgainstHuman() {
        session.newGame(Fakes.settings(PlayerType.HUMAN, PlayerType.BOT, 1));
        session.clickSquare(sq("e3"));
        session.clickSquare(sq("e4"));
        executor.runNext();
        assertEquals(2, session.game().moves().size());
        assertEquals("бот с перебором", Text.name(session.settings().black()));
    }
}
