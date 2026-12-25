package greatchess.ui;

import greatchess.game.Game;
import greatchess.game.GameEvent;
import greatchess.game.Move;
import greatchess.model.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextTest {

    @Test
    void describesMoveInRussian() {
        Game game = new Game();
        List<GameEvent> events = game.makeMove(Move.parse("e3-e4"));
        assertEquals("1. белые: пешка e3-e4", Text.describe(events.get(0)));
    }

    @Test
    void everyPieceHasAName() {
        for (PieceType type : PieceType.values()) {
            assertTrue(Text.name(type).length() > 2);
            assertTrue(Character.isUpperCase(Text.capitalized(type).charAt(0)));
        }
    }
}
