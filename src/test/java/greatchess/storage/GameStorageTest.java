package greatchess.storage;

import greatchess.bot.PlayerType;
import greatchess.game.Game;
import greatchess.game.Move;
import greatchess.model.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStorageTest {

    private static SavedGame savedGame(Game game) {
        return new SavedGame(
                game,
                PlayerType.HUMAN,
                PlayerType.RANDOM,
                3,
                7,
                123456789L);
    }

    private static Game afterTwoMoves() {
        Game game = new Game();
        game.makeMove(Move.parse("e3-e4"));
        game.makeMove(Move.parse("e8-e7"));
        return game;
    }

    @Test
    void saveAndLoadRestoreEverything(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("game.json");
        SavedGame saved = savedGame(afterTwoMoves());

        GameStorage.save(saved, file);
        SavedGame loaded = GameStorage.load(file);

        assertEquals(saved.game().board(), loaded.game().board());
        assertEquals(saved.game().moves(), loaded.game().moves());
        assertEquals(saved.game().sideToMove(), loaded.game().sideToMove());
        assertEquals(saved.white(), loaded.white());
        assertEquals(saved.black(), loaded.black());
        assertEquals(saved.depth(), loaded.depth());
        assertEquals(saved.seed(), loaded.seed());
        assertEquals(saved.randomState(), loaded.randomState());
    }

    @Test
    void historyIsRestoredSoLoadedGameCanUndo() throws IOException {
        SavedGame loaded = GameStorage.fromJson(GameStorage.toJson(savedGame(afterTwoMoves())));

        loaded.game().undo();
        loaded.game().undo();

        assertEquals(new Game().board(), loaded.game().board());
    }

    @Test
    void gameFromCustomPositionIsRestored() throws IOException {
        Game game = new Game(board("Kc9 ka10 Mh8 pe5"), Color.BLACK);
        game.makeMove(Move.parse("e5-e4"));

        Game loaded = GameStorage.fromJson(GameStorage.toJson(savedGame(game))).game();

        assertEquals(game.startBoard(), loaded.startBoard());
        assertEquals(Color.BLACK, loaded.startSide());
        assertEquals(game.board(), loaded.board());
    }

    @ParameterizedTest
    @ValueSource(strings = {"не json", "{}", "[]", "{\"format\": \"great-chess\", \"version\": 1}"})
    void brokenFileIsRejected(String json) {
        assertThrows(SaveFormatException.class, () -> GameStorage.fromJson(json));
    }

    @Test
    void zeroSearchDepthIsRejected() {
        String json = GameStorage.toJson(savedGame(afterTwoMoves()));
        String broken = json.replace("\"depth\": 3", "\"depth\": 0");

        assertThrows(SaveFormatException.class, () -> GameStorage.fromJson(broken));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"e3-e4\"     | \"e3-e5\"",        // недопустимый ход в журнале
            "\"e8-e7\"     | \"e8-e9\"",
            "\"IN_PROGRESS\" | \"WHITE_WINS\""})  // итог не совпадает с ходами
    void tamperedFileIsRejected(String from, String to) {
        String json = GameStorage.toJson(savedGame(afterTwoMoves()));
        assertTrue(json.contains(from));
        assertThrows(SaveFormatException.class, () -> GameStorage.fromJson(json.replace(from, to)));
    }
}
