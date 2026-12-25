package greatchess.bot;

import greatchess.game.Game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Сравнение времени однопоточного и параллельного перебора на одних и тех же позициях.
 * Ничего не печатает: возвращает строки таблицы, а показывает их уже интерфейс.
 */
public final class Benchmark {

    /** Сколько раз повторяется каждый замер; берётся лучшее время. */
    public static final int REPEATS = 3;

    private final int depth;
    private final int threads;
    private final long seed;

    /**
     * Строка таблицы: одна позиция.
     *
     * @param position      название позиции
     * @param singleMillis  время одного потока, мс
     * @param parallelMillis время параллельного перебора, мс
     * @param singleNodes   просмотрено позиций одним потоком
     * @param parallelNodes просмотрено позиций параллельно
     * @param sameAnswer    совпали ли лучший ход и оценка
     */
    public record Row(String position, double singleMillis, double parallelMillis,
                      long singleNodes, long parallelNodes, boolean sameAnswer) {

        /**
         * Во сколько раз параллельный перебор быстрее.
         *
         * @return отношение времени одного потока ко времени параллельного перебора
         */
        public double speedup() {
            return singleMillis / parallelMillis;
        }
    }

    /**
     * Создаёт замер.
     *
     * @param depth   глубина перебора
     * @param threads число потоков параллельного перебора
     * @param seed    посев для получения позиций из партии бота с самим собой
     */
    public Benchmark(int depth, int threads, long seed) {
        this.depth = depth;
        this.threads = threads;
        this.seed = seed;
    }

    /**
     * Выполняет замер.
     *
     * @param progress получает каждую готовую строку (можно показывать по мере готовности)
     * @return все строки
     */
    public List<Row> run(Consumer<Row> progress) {
        Map<String, Game> positions = positions(seed);
        List<Row> rows = new ArrayList<>();
        Searcher sequential = new SequentialSearch();
        try (ParallelSearch parallel = new ParallelSearch(threads)) {
            // прогрев: чтобы виртуальная машина успела скомпилировать горячий код
            for (Game game : positions.values()) {
                sequential.search(game.board(), game.sideToMove(), Math.max(1, depth - 1));
                parallel.search(game.board(), game.sideToMove(), Math.max(1, depth - 1));
            }
            positions.forEach((name, game) -> {
                Timed one = measure(sequential, game);
                Timed many = measure(parallel, game);
                Row row = new Row(name, one.millis(), many.millis(), one.result().nodes(),
                        many.result().nodes(), one.result().sameAnswer(many.result()));
                rows.add(row);
                progress.accept(row);
            });
        }
        return rows;
    }

    private record Timed(SearchResult result, double millis) {
    }

    /** Начальная позиция и две позиции из партии бота с самим собой (воспроизводятся по посеву). */
    private static Map<String, Game> positions(long seed) {
        Map<String, Game> positions = new LinkedHashMap<>();
        positions.put("начало", new Game());
        positions.put("дебют", playedGame(10, seed));
        positions.put("середина", playedGame(30, seed));
        positions.values().removeIf(game -> game.status().isOver());
        return positions;
    }

    private static Game playedGame(int plies, long seed) {
        Game game = new Game();
        Bot bot = new SearchBot(new SequentialSearch(), 2, new SeededRandom(seed));
        while (game.moves().size() < plies && !game.status().isOver()) {
            game.makeMove(bot.chooseMove(game));
        }
        return game;
    }

    private Timed measure(Searcher searcher, Game game) {
        SearchResult result = null;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < REPEATS; i++) {
            long start = System.nanoTime();
            result = searcher.search(game.board(), game.sideToMove(), depth);
            best = Math.min(best, (System.nanoTime() - start) / 1e6);
        }
        return new Timed(result, best);
    }
}
