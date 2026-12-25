package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Square;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

/** Ничья по недостаточности материала. */
public final class DrawRules {

    private DrawRules() {
    }

    /**
     * Ничья, если никакой последовательностью ходов нельзя поставить мат. Это бывает, когда
     * кроме королей на доске: ничего; или один конь; или только слоны одного цвета полей.
     *
     * @param board доска
     * @return true, если мат невозможен
     */
    public static boolean isInsufficientMaterial(Board board) {
        int knights = 0;
        boolean lightBishop = false;
        boolean darkBishop = false;
        for (Square square : Square.all()) {
            Piece piece = board.get(square);
            if (piece == null || piece.type() == PieceType.KING) {
                continue;
            }
            if (piece.type() == PieceType.KNIGHT) {
                knights++;
            } else if (piece.type() == PieceType.BISHOP) {
                if (square.isLight()) {
                    lightBishop = true;
                } else {
                    darkBishop = true;
                }
            } else {
                return false; // пешка (станет генералом) или сильная фигура: мат возможен
            }
        }
        if (knights == 0) {
            return !(lightBishop && darkBishop);
        }
        return knights == 1 && !lightBishop && !darkBishop;
    }
}
