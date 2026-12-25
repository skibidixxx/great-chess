package greatchess.bot;

import greatchess.game.StandardSetup;
import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluatorTest {

    @Test
    void initialPositionIsEqual() {
        assertEquals(0, Evaluator.evaluate(StandardSetup.board(), Color.WHITE));
    }

    @Test
    void scoreForOpponentIsNegated() {
        Board board = board("Ke1 ke10 Gd4 rh7 Pb8");
        int white = Evaluator.evaluate(board, Color.WHITE);
        assertEquals(-white, Evaluator.evaluate(board, Color.BLACK));
        assertTrue(white > 0);
    }

    @Test
    void compoundPiecesAreWorthMore() {
        int[] values = Stream.of(PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK,
                        PieceType.VIZIER, PieceType.WAR_MACHINE, PieceType.GENERAL, PieceType.GIRAFFE)
                .mapToInt(Evaluator::value)
                .toArray();
        for (int i = 1; i < values.length; i++) {
            assertTrue(values[i] > values[i - 1]);
        }
    }

    @Test
    void advancedPawnIsBetter() {
        assertTrue(Evaluator.evaluate(board("Ke1 ke10 Pa8"), Color.WHITE)
                > Evaluator.evaluate(board("Ke1 ke10 Pa3"), Color.WHITE));
    }
}
