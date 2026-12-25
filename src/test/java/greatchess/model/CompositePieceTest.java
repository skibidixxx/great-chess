package greatchess.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;

import static greatchess.Positions.board;
import static greatchess.Positions.squares;
import static greatchess.Positions.targets;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CompositePieceTest {

    @ParameterizedTest
    @CsvSource({"G, 35", "J, 43", "V, 25", "M, 26"})
    void compoundPieceFromCenter(char piece, int expected) {
        assertEquals(expected, targets(board(piece + "e5"), "e5").size());
    }

    /** Жираф на загромождённой доске ходит ровно так же, как ладья, слон и конь вместе. */
    @Test
    void giraffeIsUnionOfRookBishopAndKnight() {
        String others = " Nd4 re8 ng5 bc7 Rh5";
        Set<Square> union = new HashSet<>(targets(board("Re5" + others), "e5"));
        union.addAll(targets(board("Be5" + others), "e5"));
        union.addAll(targets(board("Ne5" + others), "e5"));

        assertEquals(union, targets(board("Je5" + others), "e5"));
    }

    @Test
    void surroundedGiraffeCanOnlyJumpLikeKnight() {
        Board board = board("Ja1 Na2 Nb2 Nb1");
        assertEquals(squares("b3 c2"), targets(board, "a1"));
    }
}
