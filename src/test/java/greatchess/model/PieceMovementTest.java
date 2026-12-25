package greatchess.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static greatchess.Positions.board;
import static greatchess.Positions.sq;
import static greatchess.Positions.squares;
import static greatchess.Positions.targets;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PieceMovementTest {

    @ParameterizedTest
    @CsvSource({"R, e5, 18", "B, e5, 17", "N, e5, 8", "K, e5, 8", "R, a1, 18", "B, a1, 9", "K, a1, 3"})
    void numberOfMovesOnEmptyBoard(char piece, String square, int expected) {
        Board board = board(piece + square);
        assertEquals(expected, targets(board, square).size());
    }

    @Test
    void knightFromCornerHasTwoMoves() {
        assertEquals(squares("b3 c2"), targets(board("Na1"), "a1"));
    }

    @Test
    void slidingPieceStopsBeforeOwnPieceAndCapturesEnemy() {
        Board board = board("Ra1 Ka4 bc1");
        assertEquals(squares("a2 a3 b1 c1"), targets(board, "a1"));
    }

    @Test
    void knightJumpsOverPieces() {
        Board board = board("Nb1 Ra1 Rc1 Ra2 Rb2 Rc2");
        assertEquals(squares("a3 c3 d2"), targets(board, "b1"));
    }

    @Test
    void slidingAttackIsBlockedByAnyPiece() {
        Board board = board("Ra1 na5 kj10");
        assertTrue(board.get(sq("a1")).attacks(board, sq("a1"), sq("a5")));
        assertFalse(board.get(sq("a1")).attacks(board, sq("a1"), sq("a8")));
        assertFalse(board.get(sq("a1")).attacks(board, sq("a1"), sq("b2")));
    }
}
