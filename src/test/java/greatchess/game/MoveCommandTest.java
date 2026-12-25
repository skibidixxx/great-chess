package greatchess.game;

import greatchess.model.Board;
import greatchess.model.piece.Piece;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static greatchess.Positions.board;
import static greatchess.Positions.sq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveCommandTest {

    @Test
    void undoRestoresQuietMove() {
        Board board = board("Ke1 ke10 Ra1");
        Board before = board.copy();
        MoveCommand command = new MoveCommand(board, Move.parse("a1-a5"));

        command.execute();
        assertEquals(Piece.fromSymbol('R'), board.get(sq("a5")));
        command.undo();

        assertEquals(before, board);
    }

    @Test
    void undoRestoresCapturedPiece() {
        Board board = board("Ke1 ke10 Ra1 ga5");
        Board before = board.copy();
        MoveCommand command = new MoveCommand(board, Move.parse("a1-a5"));

        command.execute();
        assertEquals(Piece.fromSymbol('g'), command.captured().orElseThrow());
        command.undo();

        assertEquals(before, board);
    }

    @Test
    void undoTurnsGeneralBackIntoPawn() {
        Board board = board("Ke1 kg8 Pb9 rc10");
        Board before = board.copy();
        MoveCommand command = new MoveCommand(board, Move.parse("b9-c10"));

        command.execute();
        assertTrue(command.isPromotion());
        assertEquals(Piece.fromSymbol('G'), board.get(sq("c10")));
        command.undo();

        assertEquals(before, board);
        assertEquals(sq("e1"), board.kingSquare(greatchess.model.Color.WHITE));
    }

    @Test
    void commandCannotRunTwice() {
        MoveCommand command = new MoveCommand(board("Ke1 ke10"), Move.parse("e1-e2"));
        assertThrows(IllegalStateException.class, command::undo);
        command.execute();
        assertThrows(IllegalStateException.class, command::execute);
    }

    @ParameterizedTest
    @CsvSource({"e3-e4, e3, e4", "e3e4, e3, e4", "' E3 e4 ', e3, e4", "e3xf4, e3, f4", "a9a10, a9, a10",
            "a10a1, a10, a1"})
    void parsesDifferentNotations(String text, String from, String to) {
        assertEquals(new Move(sq(from), sq(to)), Move.parse(text));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"e3", "k1-a1", "a11a1", "e3--e4", "ход"})
    void rejectsGarbage(String text) {
        assertThrows(IllegalArgumentException.class, () -> Move.parse(text));
    }
}
