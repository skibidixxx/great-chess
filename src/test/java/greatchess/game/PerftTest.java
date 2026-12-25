package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Perft - стандартная проверка генератора ходов: считаем все цепочки допустимых ходов заданной длины.
 * Ошибка хотя бы в одном правиле (шах, связка, взятие, превращение) меняет это число.
 */
class PerftTest {

    private static long perft(Board board, Color side, int depth) {
        if (depth == 0) {
            return 1;
        }
        long count = 0;
        for (Move move : MoveGenerator.legalMoves(board, side)) {
            MoveCommand command = new MoveCommand(board, move);
            command.execute();
            count += perft(board, side.opposite(), depth - 1);
            command.undo();
        }
        return count;
    }

    @Test
    void fromInitialPosition() {
        Board board = StandardSetup.board();

        assertEquals(24, perft(board, Color.WHITE, 1));
        assertEquals(576, perft(board, Color.WHITE, 2));
        assertEquals(18705, perft(board, Color.WHITE, 3));
    }

    /** Много пешек у последней горизонтали: проверяет превращения обоих цветов и защиту королей. */
    @Test
    void withPromotions() {
        Board board = Board.fromRows(List.of(
                "....k..r..",
                "PP..P..P..",
                "..........",
                "...v....j.",
                "..M.......",
                "......m...",
                "....n.....",
                "g.........",
                "pp.p....pp",
                "R....K...."));

        assertEquals(73504, perft(board, Color.WHITE, 3));
    }
}
