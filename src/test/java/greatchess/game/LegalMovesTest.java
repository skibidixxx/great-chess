package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegalMovesTest {

    private static Set<String> legal(Board board) {
        return MoveGenerator.legalMoves(board, Color.WHITE).stream().map(Move::toString).collect(Collectors.toSet());
    }

    @Test
    void kingCannotStepIntoAttackedSquare() {
        assertEquals(Set.of("a1-a2"), legal(board("Ka1 rb10 kj10")));
    }

    @Test
    void pinnedPieceMayOnlyStayOnTheLine() {
        Set<String> moves = legal(board("Ka1 Ra5 ra10 kj10"));
        assertTrue(moves.contains("a5-a10"), "взять связывающую ладью можно");
        assertFalse(moves.contains("a5-b5"), "уходить с линии нельзя");
    }

    @Test
    void inCheckOnlyEvasionsAreLegal() {
        assertEquals(Set.of("a1-b1", "a1-b2", "e5-a5"), legal(board("Ka1 Re5 ra10 kj10")));
    }

    @Test
    void kingCannotCaptureDefendedPiece() {
        assertFalse(legal(board("Ka1 gb2 rb10 kj10")).contains("a1-b2"));
    }

    @Test
    void kingsCannotStandNextToEachOther() {
        Set<String> moves = legal(board("Ke1 ke3"));
        assertEquals(Set.of("e1-d1", "e1-f1"), moves);
    }

    /** Шах прыжком коня (часть хода боевой машины) нельзя закрыть другой фигурой. */
    @Test
    void knightStyleCheckCannotBeBlocked() {
        assertEquals(Set.of("e1-d1", "e1-e2"), legal(board("Ke1 Ra2 mf3 kj10")));
    }

    /** Боевая машина и ладья шахуют одновременно: взять одну из них мало, можно только уйти королём. */
    @Test
    void doubleCheckCanOnlyBeAnsweredByKingMove() {
        assertEquals(Set.of("e1-d1"), legal(board("Ke1 Ra3 re5 mf3 kj10")));
    }

    @Test
    void generationDoesNotChangeTheBoard() {
        Board board = board("Ke1 Ra2 mf3 kj10 Pd2 pc3");
        Board before = board.copy();
        legal(board);
        assertEquals(before, board);
    }
}
