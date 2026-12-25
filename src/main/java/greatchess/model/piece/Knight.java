package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Конь: прыжок буквой «Г». */
public final class Knight extends Piece {

    private static final MovementRule MOVEMENT = Movements.KNIGHT_JUMP;

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public Knight(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.KNIGHT;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
