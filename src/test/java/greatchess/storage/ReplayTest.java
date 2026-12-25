package greatchess.storage;

import greatchess.bot.Bot;
import greatchess.bot.PlayerType;
import greatchess.bot.RandomBot;
import greatchess.bot.SeededRandom;
import greatchess.game.Game;
import greatchess.game.Move;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Повтор партии по журналу и продолжение после загрузки. */
class ReplayTest {

    private static void play(Game game, Bot bot, int plies) {
        for (int i = 0; i < plies && !game.status().isOver(); i++) {
            game.makeMove(bot.chooseMove(game));
        }
    }

    @Test
    void replayingJournalGivesTheSamePosition() {
        Game game = new Game();
        play(game, new RandomBot(new SeededRandom(6)), 1000);

        Game replay = new Game(game.startBoard(), game.startSide());
        for (Move move : game.moves()) {
            replay.makeMove(move);
        }

        assertEquals(game.board(), replay.board());
        assertEquals(game.status(), replay.status());
    }

    /** Сохранили на середине, загрузили и доиграли - получилась та же партия, что без перерыва. */
    @Test
    void loadedGameContinuesExactlyAsUninterrupted() throws IOException {
        Game uninterrupted = new Game();
        play(uninterrupted, new RandomBot(new SeededRandom(11)), 100);
        assertEquals(100, uninterrupted.moves().size());

        Game game = new Game();
        SeededRandom random = new SeededRandom(11);
        play(game, new RandomBot(random), 40);
        String json = GameStorage.toJson(new SavedGame(
                game,
                PlayerType.RANDOM,
                PlayerType.RANDOM,
                3,
                11,
                random.state()));

        SavedGame loaded = GameStorage.fromJson(json);
        play(loaded.game(), new RandomBot(new SeededRandom(loaded.randomState())), 60);

        assertEquals(uninterrupted.moves(), loaded.game().moves());
        assertEquals(uninterrupted.board(), loaded.game().board());
    }
}
