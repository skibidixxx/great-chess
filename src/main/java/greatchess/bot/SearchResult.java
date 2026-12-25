package greatchess.bot;

import greatchess.game.Move;

import java.util.List;

/**
 * Результат перебора.
 *
 * @param bestMoves все ходы с лучшей оценкой, в порядке перебора
 * @param score     оценка лучших ходов для ходящей стороны
 * @param nodes     сколько позиций просмотрено
 */
public record SearchResult(List<Move> bestMoves, int score, long nodes) {

    /**
     * Копирует список, чтобы результат был неизменяемым.
     *
     * @param bestMoves лучшие ходы
     * @param score     их оценка
     * @param nodes     сколько позиций просмотрено
     */
    public SearchResult {
        bestMoves = List.copyOf(bestMoves);
    }

    /**
     * Первый из лучших ходов.
     *
     * @return ход
     */
    public Move best() {
        return bestMoves.get(0);
    }

    /**
     * Тот же ли это ответ: те же лучшие ходы с той же оценкой. Число позиций не сравнивается.
     *
     * @param other другой результат
     * @return true, если ответы совпадают
     */
    public boolean sameAnswer(SearchResult other) {
        return score == other.score && bestMoves.equals(other.bestMoves);
    }
}
