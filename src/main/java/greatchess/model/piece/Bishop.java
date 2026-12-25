package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Слон: по диагоналям. */
public final class Bishop extends Piece {

    private static final MovementRule MOVEMENT = Movements.DIAGONAL;

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public Bishop(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.BISHOP;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
