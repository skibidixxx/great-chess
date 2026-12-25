package greatchess.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import greatchess.bot.PlayerType;
import greatchess.game.Game;
import greatchess.game.GameStatus;
import greatchess.game.IllegalMoveException;
import greatchess.game.Move;
import greatchess.model.Board;
import greatchess.model.Color;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Сохранение партии в JSON. В файле лежат начальная позиция, журнал ходов и текущая позиция.
 * При загрузке ходы повторяются с начала, а результат сверяется с сохранённой позицией:
 * так восстанавливается и история (можно отменять ходы), и проверяется целостность файла.
 */
public final class GameStorage {

    private static final String FORMAT = "great-chess";
    private static final int VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private GameStorage() {
    }

    private record Position(Color sideToMove, List<String> rows) {
    }

    private record SaveData(
            String format,
            Integer version,
            Long seed,
            Long randomState,
            PlayerType white,
            PlayerType black,
            Integer depth,
            Position start,
            List<String> moves,
            Position position,
            GameStatus status) {
    }

    /**
     * Сохраняет партию в файл.
     *
     * @param saved партия
     * @param file  путь к файлу
     * @throws IOException если файл не записать
     */
    public static void save(SavedGame saved, Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, toJson(saved), StandardCharsets.UTF_8);
    }

    /**
     * Загружает партию из файла.
     *
     * @param file путь к файлу
     * @return партия
     * @throws IOException         если файл не прочитать
     * @throws SaveFormatException если файл повреждён
     */
    public static SavedGame load(Path file) throws IOException {
        return fromJson(Files.readString(file, StandardCharsets.UTF_8));
    }

    /**
     * Партия в виде JSON.
     *
     * @param saved партия
     * @return строка JSON
     */
    public static String toJson(SavedGame saved) {
        Game game = saved.game();
        SaveData data = new SaveData(
                FORMAT,
                VERSION,
                saved.seed(),
                saved.randomState(),
                saved.white(),
                saved.black(),
                saved.depth(),
                new Position(game.startSide(), game.startBoard().toRows()),
                game.moves().stream().map(Move::toString).toList(),
                new Position(game.sideToMove(), game.board().toRows()),
                game.status());
        return GSON.toJson(data);
    }

    /**
     * Восстанавливает партию из JSON.
     *
     * @param json строка JSON
     * @return партия
     * @throws SaveFormatException если данные неверны или ходы не дают сохранённую позицию
     */
    public static SavedGame fromJson(String json) throws SaveFormatException {
        SaveData data;
        try {
            data = GSON.fromJson(json, SaveData.class);
        } catch (JsonParseException e) {
            throw new SaveFormatException("Это не файл сохранения (ошибка JSON)", e);
        }
        checkHeader(data);
        try {
            Game game = new Game(Board.fromRows(data.start().rows()), data.start().sideToMove());
            for (String move : data.moves()) {
                game.makeMove(Move.parse(move));
            }
            boolean matches = game.board().toRows().equals(data.position().rows())
                    && game.sideToMove() == data.position().sideToMove()
                    && game.status() == data.status();
            if (!matches) {
                throw new SaveFormatException("Позиция в файле не совпадает с позицией после повтора ходов");
            }
            return new SavedGame(
                    game,
                    data.white(),
                    data.black(),
                    data.depth(),
                    data.seed(),
                    data.randomState());
        } catch (IllegalArgumentException | IllegalMoveException e) {
            throw new SaveFormatException("Ошибка в файле сохранения: " + e.getMessage(), e);
        }
    }

    private static void checkHeader(SaveData data) throws SaveFormatException {
        if (data == null || !FORMAT.equals(data.format()) || !Integer.valueOf(VERSION).equals(data.version())) {
            throw new SaveFormatException("Неизвестный формат файла");
        }
        boolean complete = Stream.of(data.seed(), data.randomState(), data.white(), data.black(),
                        data.depth(),
                        data.start(), data.moves(), data.position(), data.status())
                .allMatch(Objects::nonNull);
        if (!complete || data.start().sideToMove() == null || data.position().sideToMove() == null) {
            throw new SaveFormatException("В файле сохранения не хватает полей");
        }
        if (data.depth() < 1) {
            throw new SaveFormatException("Неверная глубина перебора: " + data.depth());
        }
    }
}
