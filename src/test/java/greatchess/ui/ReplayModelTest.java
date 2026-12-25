package greatchess.ui;

import greatchess.bot.PlayerType;
import greatchess.bot.RandomBot;
import greatchess.bot.SeededRandom;
import greatchess.game.Game;
import greatchess.storage.GameStorage;
import greatchess.storage.SavedGame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Повтор партии по журналу восстанавливает ту же позицию. */
class ReplayModelTest {

    private static SavedGame playedGame(int plies) {
        Game game = new Game();
        RandomBot bot = new RandomBot(new SeededRandom(11));
        for (int i = 0; i < plies && !game.status().isOver(); i++) {
            game.makeMove(bot.chooseMove(game));
        }
        return new SavedGame(game, PlayerType.RANDOM, PlayerType.RANDOM, 1, 11, 0);
    }

    @Test
    void stepsForwardAndBack() {
        ReplayModel replay = new ReplayModel(playedGame(12));
        assertTrue(replay.atStart());
        assertEquals(12, replay.length());
        assertNull(replay.lastMove());
        assertFalse(replay.forward().isEmpty());
        assertFalse(replay.forward().isEmpty());
        assertEquals(2, replay.position());
        assertEquals(2, replay.game().moves().size());
        replay.back();
        assertEquals(1, replay.position());
        replay.toEnd();
        assertTrue(replay.atEnd());
        assertTrue(replay.forward().isEmpty());
        assertTrue(replay.matchesSaved());
        replay.toStart();
        assertEquals(new Game().board(), replay.game().board());
    }

    @Test
    void opensFromFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("replay.save.json");
        GameStorage.save(playedGame(7), file);
        ReplayModel replay = ReplayModel.open(file);
        assertEquals(7, replay.toEnd().stream().filter(e -> e instanceof greatchess.game.GameEvent.MoveMade).count());
        assertTrue(replay.matchesSaved());
    }

    @Test
    void panelShowsProgress() {
        ReplayPanel panel = new ReplayPanel(new ReplayModel(playedGame(3)));
        panel.setSize(900, 600);
        Fakes.layout(panel);
        assertEquals("Ход 0 из 3", panel.statusText());
        panel.stepForward();
        panel.stepForward();
        panel.stepForward();
        assertEquals("Ход 3 из 3. Позиция совпадает с сохранённой.", panel.statusText());
    }
}
