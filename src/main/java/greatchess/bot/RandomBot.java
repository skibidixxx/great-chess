package greatchess.bot;

import greatchess.game.Game;
import greatchess.game.Move;

import java.util.List;
import java.util.Objects;

/** Бот, который ходит случайно (но воспроизводимо — по посеву). */
public final class RandomBot implements Bot {

    private final SeededRandom random;

    /**
     * Создаёт бота.
     *
     * @param random генератор случайных чисел партии
     */
    public RandomBot(SeededRandom random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> moves = game.legalMoves();
        if (moves.isEmpty()) {
            throw new IllegalStateException("Нет ходов: партия окончена");
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
