package greatchess.ui;

import greatchess.game.Game;
import greatchess.game.GameEvent;
import greatchess.game.Move;
import greatchess.storage.GameStorage;
import greatchess.storage.SavedGame;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Повтор партии по журналу ходов: позиция восстанавливается заново от начальной, шаг за шагом.
 * В конце позиция сверяется с той, что лежит в файле.
 */
final class ReplayModel {

    private final SavedGame saved;
    private final Game copy;
    private final List<Move> moves;
    private int position;

    /**
     * Создаёт повтор из сохранённой партии.
     *
     * @param saved сохранённая партия
     */
    ReplayModel(SavedGame saved) {
        this.saved = saved;
        Game original = saved.game();
        copy = new Game(original.startBoard(), original.startSide());
        moves = original.moves();
    }

    /**
     * Читает партию из файла.
     *
     * @param file файл
     * @return повтор, стоящий на начальной позиции
     * @throws IOException если файл не читается или испорчен
     */
    static ReplayModel open(Path file) throws IOException {
        return new ReplayModel(GameStorage.load(file));
    }

    Game game() {
        return copy;
    }

    /** Сколько ходов уже показано. */
    int position() {
        return position;
    }

    int length() {
        return moves.size();
    }

    boolean atStart() {
        return position == 0;
    }

    boolean atEnd() {
        return position == moves.size();
    }

    /** Последний показанный ход или {@code null} в начале. */
    Move lastMove() {
        return position == 0 ? null : moves.get(position - 1);
    }

    /**
     * Показать следующий ход.
     *
     * @return события этого хода; пусто, если журнал закончился
     */
    List<GameEvent> forward() {
        if (atEnd()) {
            return List.of();
        }
        List<GameEvent> events = copy.makeMove(moves.get(position));
        position++;
        return events;
    }

    /** Вернуться на ход назад. */
    void back() {
        if (!atStart()) {
            copy.undo();
            position--;
        }
    }

    void toStart() {
        while (!atStart()) {
            back();
        }
    }

    /**
     * Доиграть до конца журнала.
     *
     * @return события всех оставшихся ходов
     */
    List<GameEvent> toEnd() {
        List<GameEvent> all = new java.util.ArrayList<>();
        while (!atEnd()) {
            all.addAll(forward());
        }
        return all;
    }

    /** Совпадает ли позиция после повтора всего журнала с сохранённой. */
    boolean matchesSaved() {
        Game original = saved.game();
        return copy.board().equals(original.board()) && copy.sideToMove() == original.sideToMove();
    }
}
