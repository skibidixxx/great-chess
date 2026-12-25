package greatchess.bot;

import greatchess.model.Board;
import greatchess.model.Color;

/** Перебор ходов на заданную глубину. */
public interface Searcher {

    /**
     * Ищет лучшие ходы.
     *
     * @param board доска (не изменяется)
     * @param side  чей ход
     * @param depth глубина в полуходах, не меньше 1
     * @return результат перебора
     * @throws IllegalStateException если ходов нет
     */
    SearchResult search(Board board, Color side, int depth);
}
