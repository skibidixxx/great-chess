package greatchess.bot;

import greatchess.game.Game;
import greatchess.game.GameStatus;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Полные партии из зафиксированного посева. */
class FullGameTest {

    /** Партия двух случайных ботов до конца (или до лимита полуходов). */
    private static Game randomGame(long seed, int limit) {
        Game game = new Game();
        Bot bot = new RandomBot(new SeededRandom(seed));
        while (!game.status().isOver() && game.moves().size() < limit) {
            game.makeMove(bot.chooseMove(game));
        }
        return game;
    }

    @Test
    void fullGameEndsWithCheckmate() {
        Game game = randomGame(6, 2000);

        assertEquals(GameStatus.WHITE_WINS, game.status());
        assertEquals(155, game.moves().size());
    }

    @Test
    void fullGameEndsWithInsufficientMaterial() {
        Game game = randomGame(1, 2000);

        assertEquals(GameStatus.INSUFFICIENT_MATERIAL, game.status());
        assertEquals(774, game.moves().size());
    }

    @Test
    void sameSeedGivesSameGame() {
        Game first = randomGame(123, 300);
        Game second = randomGame(123, 300);

        assertEquals(first.moves(), second.moves());
        assertEquals(first.board(), second.board());
        assertNotEquals(first.moves(), randomGame(124, 300).moves());
    }

    @Test
    void generatorContinuesFromSavedState() {
        SeededRandom original = new SeededRandom(42);
        original.nextInt(100);
        SeededRandom restored = new SeededRandom(original.state());

        assertEquals(original.nextLong(), restored.nextLong());
    }

    @Test
    void mechanicsPrintNothingToConsole() {
        PrintStream out = System.out;
        PrintStream err = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        System.setErr(new PrintStream(captured));
        try {
            randomGame(6, 2000);
        } finally {
            System.setOut(out);
            System.setErr(err);
        }
        assertEquals("", captured.toString());
    }

    @Test
    void botCannotMoveInFinishedGame() {
        Game game = randomGame(6, 2000);
        Bot bot = new RandomBot(new SeededRandom(1));
        assertThrows(IllegalStateException.class, () -> bot.chooseMove(game));
    }
}
