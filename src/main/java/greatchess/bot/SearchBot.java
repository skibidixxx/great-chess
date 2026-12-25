package greatchess.bot;

import greatchess.game.Game;
import greatchess.game.Move;

import java.util.List;
import java.util.Objects;

/** Бот с перебором: из равных по оценке ходов выбирает случайный (по посеву). */
public final class SearchBot implements Bot {

    private final Searcher searcher;
    private final int depth;
    private final SeededRandom random;

    /**
     * Создаёт бота.
     *
     * @param searcher однопоточный или параллельный перебор
     * @param depth    глубина в полуходах
     * @param random   генератор случайных чисел партии
     */
    public SearchBot(Searcher searcher, int depth, SeededRandom random) {
        this.searcher = Objects.requireNonNull(searcher, "searcher");
        this.depth = depth;
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Move chooseMove(Game game) {
        if (game.status().isOver()) {
            throw new IllegalStateException("Партия окончена");
        }
        List<Move> best = searcher.search(game.board(), game.sideToMove(), depth).bestMoves();
        // генератор используется только здесь, в одном потоке — поэтому всё воспроизводимо
        return best.get(random.nextInt(best.size()));
    }
}
