package greatchess.bot;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

/**
 * Оценка позиции в сотых долях пешки: материал плюс небольшие бонусы
 * за фигуры в центре и за продвинутые пешки.
 */
public final class Evaluator {

    private Evaluator() {
    }

    /**
     * Ценность фигуры.
     *
     * @param type вид фигуры
     * @return ценность (король не оценивается)
     */
    public static int value(PieceType type) {
        // switch без default: если появится новая фигура, компилятор потребует указать её цену
        return switch (type) {
            case KING -> 0;
            case PAWN -> 100;
            case KNIGHT -> 300;
            case BISHOP -> 350;
            case ROOK -> 550;
            case VIZIER -> 800;
            case WAR_MACHINE -> 900;
            case GENERAL -> 1000;
            case GIRAFFE -> 1300;
        };
    }

    /**
     * Оценка позиции с точки зрения одной стороны.
     *
     * @param board доска
     * @param side  за кого считаем
     * @return положительное число — у этой стороны преимущество
     */
    public static int evaluate(Board board, Color side) {
        int score = 0;
        for (Square square : Square.all()) {
            Piece piece = board.get(square);
            if (piece != null) {
                int value = value(piece.type()) + positionBonus(piece, square);
                score += piece.color() == side ? value : -value;
            }
        }
        return score;
    }

    private static int positionBonus(Piece piece, Square square) {
        if (piece.type() == PieceType.KING) {
            return 0;
        }
        if (piece.type() == PieceType.PAWN) {
            // чем ближе к превращению, тем дороже пешка
            int progress = piece.color() == Color.WHITE ? square.rank() : Square.SIZE - 1 - square.rank();
            return progress * progress;
        }
        // расстояние до центра: от 1 (центр) до 9 (угол)
        int distance = (Math.abs(2 * square.file() - 9) + Math.abs(2 * square.rank() - 9)) / 2;
        return 2 * (9 - distance);
    }
}
