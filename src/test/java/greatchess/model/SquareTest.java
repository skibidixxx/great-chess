package greatchess.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SquareTest {

    @Test
    void parsesCornersIncludingTenthRank() {
        assertEquals(Square.of(0, 0), Square.parse("a1"));
        assertEquals(Square.of(9, 9), Square.parse("j10"));
        assertEquals(Square.of(4, 2), Square.parse("E3"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"k1", "a11", "a0", "10a", "e", ""})
    void rejectsSquaresOutsideBoard(String text) {
        assertThrows(IllegalArgumentException.class, () -> Square.parse(text));
    }

    @Test
    void notationRoundTripForAllHundredSquares() {
        assertEquals(100, Square.all().size());
        for (Square square : Square.all()) {
            assertEquals(square, Square.parse(square.toString()));
        }
    }

    @Test
    void a1IsDarkAndB1IsLight() {
        assertFalse(Square.parse("a1").isLight());
        assertTrue(Square.parse("b1").isLight());
    }
}
