package greatchess.bot;

import greatchess.game.Move;
import greatchess.game.MoveCommand;
import greatchess.game.MoveGenerator;
import greatchess.model.Board;
import greatchess.model.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Общий алгоритм перебора (паттерн «Шаблонный метод»). Наследники решают только,
 * как выполнить задачи: по очереди или в пуле потоков.
 *
 * <ol>
 * <li>Первый ход перебирается сразу: его оценка даёт первую границу отсечения.</li>
 * <li>Каждый следующий ход — задача на своей копии доски. Она берёт текущую границу,
 *     а найдя ход лучше, поднимает её для следующих.</li>
 * <li>Результаты собираются в порядке ходов, лучшие выбираются в вызывающем потоке.</li>
 * </ol>
 *
 * <p>Граница всегда на 1 меньше какой-то уже найденной точной оценки, то есть меньше лучшей.
 * Поэтому каждый из лучших ходов оценивается точно, а любой другой получает оценку ниже лучшей.
 * Значит, ответ не зависит от того, в каком порядке выполнились задачи, — меняется только
 * число просмотренных позиций.
 */
public abstract class RootSearch implements Searcher {

    /** Для наследников. */
    protected RootSearch() {
    }

    private record MoveScore(Move move, int score, long nodes) {
    }

    @Override
    public final SearchResult search(Board board, Color side, int depth) {
        if (depth < 1) {
            throw new IllegalArgumentException("Глубина должна быть не меньше 1: " + depth);
        }
        Board root = board.copy();
        List<Move> moves = new ArrayList<>(AlphaBeta.orderedMoves(root, side));
        moves.removeIf(move -> !MoveGenerator.keepsKingSafe(root, move));
        if (moves.isEmpty()) {
            throw new IllegalStateException("Нет ходов для перебора");
        }

        // общая для всех задач граница отсечения
        AtomicInteger bound = new AtomicInteger(-AlphaBeta.INFINITY);
        // первый ход считаем раньше остальных, чтобы у них уже была хорошая граница
        MoveScore first = scoreMove(root.copy(), moves.get(0), side, depth, bound);

        List<Callable<MoveScore>> tasks = new ArrayList<>();
        for (Move move : moves.subList(1, moves.size())) {
            Board copy = root.copy(); // у каждой задачи своя доска
            tasks.add(() -> scoreMove(copy, move, side, depth, bound));
        }
        List<MoveScore> scores = new ArrayList<>();
        scores.add(first);
        scores.addAll(runAll(tasks));

        int best = scores.stream().mapToInt(MoveScore::score).max().orElseThrow();
        List<Move> bestMoves = scores.stream().filter(s -> s.score() == best).map(MoveScore::move).toList();
        long nodes = scores.stream().mapToLong(MoveScore::nodes).sum();
        return new SearchResult(bestMoves, best, nodes);
    }

    private static MoveScore scoreMove(Board board, Move move, Color side, int depth, AtomicInteger bound) {
        int alpha = bound.get();
        AlphaBeta.Counter counter = new AlphaBeta.Counter();
        new MoveCommand(board, move).execute();
        int score = -AlphaBeta.negamax(board, side.opposite(), depth - 1,
                -AlphaBeta.INFINITY, -alpha, 1, counter);
        // на 1 ниже найденного, чтобы равные ему ходы тоже получили точную оценку;
        // у отсечённого хода score <= alpha, и граница от него не изменится
        bound.accumulateAndGet(score - 1, Math::max);
        return new MoveScore(move, score, counter.nodes);
    }

    /**
     * Выполняет задачи.
     *
     * @param <T>   тип результата
     * @param tasks задачи; их можно выполнять в любом порядке
     * @return результаты в том же порядке, что и задачи
     */
    protected abstract <T> List<T> runAll(List<Callable<T>> tasks);
}
