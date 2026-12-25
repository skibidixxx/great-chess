package greatchess.bot;

import greatchess.game.Game;
import greatchess.game.Move;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParallelSearchTest {

    /** Партия бота с самим собой на заданном переборе. */
    private static Game play(Searcher searcher, int depth, int plies, long seed) {
        Game game = new Game();
        Bot bot = new SearchBot(searcher, depth, new SeededRandom(seed));
        while (game.moves().size() < plies && !game.status().isOver()) {
            game.makeMove(bot.chooseMove(game));
        }
        return game;
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 8, 20})
    void parallelSearchGivesTheSameAnswer(int plies) {
        Game game = play(new SequentialSearch(), 2, plies, 5);
        try (ParallelSearch parallel = new ParallelSearch(4)) {
            for (int depth = 1; depth <= 3; depth++) {
                SearchResult expected = new SequentialSearch().search(game.board(), game.sideToMove(), depth);
                SearchResult actual = parallel.search(game.board(), game.sideToMove(), depth);
                assertEquals(expected.bestMoves(), actual.bestMoves(), "глубина " + depth);
                assertEquals(expected.score(), actual.score(), "глубина " + depth);
            }
        }
    }

    /** Порядок выполнения задач от запуска к запуску разный, а ответ всегда один. */
    @Test
    void answerDoesNotDependOnThreadScheduling() {
        Game game = play(new SequentialSearch(), 2, 16, 5);
        SearchResult expected = new SequentialSearch().search(game.board(), game.sideToMove(), 3);
        try (ParallelSearch parallel = new ParallelSearch(8)) {
            for (int run = 0; run < 20; run++) {
                assertTrue(expected.sameAnswer(parallel.search(game.board(), game.sideToMove(), 3)), "запуск " + run);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 8})
    void gameDoesNotDependOnNumberOfThreads(int threads) {
        List<Move> expected = play(new SequentialSearch(), 3, 12, 9).moves();
        try (ParallelSearch parallel = new ParallelSearch(threads)) {
            assertEquals(expected, play(parallel, 3, 12, 9).moves());
        }
    }

    @Test
    void needsAtLeastOneThread() {
        assertThrows(IllegalArgumentException.class, () -> new ParallelSearch(0));
    }
}
