package greatchess.model;

import greatchess.model.piece.General;
import greatchess.model.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static greatchess.Positions.board;
import static greatchess.Positions.sq;
import static greatchess.Positions.squares;
import static greatchess.Positions.targets;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PawnTest {

    @Test
    void movesOnlyOneSquareEvenFromStartRank() {
        assertEquals(squares("a3"), targets(board("Pa2"), "a2"));
    }

    @Test
    void blackPawnMovesDown() {
        assertEquals(squares("e7"), targets(board("pe8"), "e8"));
    }

    @Test
    void cannotMoveOrCaptureStraightAhead() {
        assertEquals(Set.of(), targets(board("Pe4 pe5"), "e4"));
    }

    @Test
    void capturesDiagonallyOnlyEnemies() {
        Board board = board("Pe4 pd5 Nf5");
        assertEquals(squares("e5 d5"), targets(board, "e4"));
    }

    @Test
    void attacksDiagonallyForwardOnly() {
        Board board = board("Pe4");
        Piece pawn = board.get(sq("e4"));
        assertTrue(pawn.attacks(board, sq("e4"), sq("f5")));
        assertFalse(pawn.attacks(board, sq("e4"), sq("e5")));
        assertFalse(pawn.attacks(board, sq("e4"), sq("f3")));
    }

    @Test
    void promotesToGeneralOnlyOnLastRank() {
        Piece white = Piece.fromSymbol('P');
        Piece black = Piece.fromSymbol('p');
        assertSame(white, white.arrivingAt(sq("e9")));
        assertEquals(new General(Color.WHITE), white.arrivingAt(sq("e10")));
        assertEquals(new General(Color.BLACK), black.arrivingAt(sq("e1")));
    }
}
