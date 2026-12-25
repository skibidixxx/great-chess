package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.PieceType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawRulesTest {

    /**
     * Проверка правила полным перебором: ставим короля и одну фигуру против короля
     * на все клетки доски 10x10 и ищем мат. Ничья - ровно тогда, когда мата нет нигде.
     */
    @ParameterizedTest
    @EnumSource(names = {"KNIGHT", "BISHOP", "ROOK", "VIZIER", "WAR_MACHINE", "GENERAL", "GIRAFFE"})
    void singlePieceRuleMatchesExhaustiveSearch(PieceType type) {
        Board sample = board("Ka1 kj10");
        sample.put(Square.parse("e5"), type.create(Color.WHITE));

        assertEquals(!mateExists(type), DrawRules.isInsufficientMaterial(sample));
    }

    private static boolean mateExists(PieceType type) {
        Board board = new Board();
        for (Square whiteKing : Square.all()) {
            for (Square blackKing : Square.all()) {
                if (Math.abs(whiteKing.file() - blackKing.file()) <= 1
                        && Math.abs(whiteKing.rank() - blackKing.rank()) <= 1) {
                    continue;
                }
                board.put(whiteKing, PieceType.KING.create(Color.WHITE));
                board.put(blackKing, PieceType.KING.create(Color.BLACK));
                for (Square square : Square.all()) {
                    if (square.equals(whiteKing) || square.equals(blackKing)) {
                        continue;
                    }
                    board.put(square, type.create(Color.WHITE));
                    if (board.isInCheck(Color.BLACK) && !MoveGenerator.hasLegalMove(board, Color.BLACK)) {
                        return true;
                    }
                    board.remove(square);
                }
                board.remove(whiteKing);
                board.remove(blackKing);
            }
        }
        return false;
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ke1 ke10",
            "Ke1 ke10 nc3",
            "Ke1 ke10 Bc1 bd2",      // слоны на полях одного цвета
            "Ke1 ke10 Bc1 Be3"})
    void drawWhenMateIsImpossible(String position) {
        assertTrue(DrawRules.isInsufficientMaterial(board(position)));
    }

    /** В каждой из этих позиций чёрным уже мат, значит ничью объявлять нельзя. */
    @ParameterizedTest
    @ValueSource(strings = {
            "Kb3 ka1 Nc2 Nc3",       // два коня
            "Kb3 ka1 Nc2 nb1",       // конь против коня
            "Kb3 ka1 Bd4 bb1"})      // разноцветные слоны
    void noDrawWhileMateIsPossible(String position) {
        Board board = board(position);
        assertTrue(board.isInCheck(Color.BLACK));
        assertFalse(MoveGenerator.hasLegalMove(board, Color.BLACK));
        assertFalse(DrawRules.isInsufficientMaterial(board));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ke1 ke10 Pa2", "Ke1 ke10 Bc1 nd6"})
    void pawnOrBishopAgainstKnightIsNotADraw(String position) {
        assertFalse(DrawRules.isInsufficientMaterial(board(position)));
    }
}
