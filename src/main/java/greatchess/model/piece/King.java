package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Король: на одну клетку в любую сторону. */
public final class King extends Piece {

    private static final MovementRule MOVEMENT = Movements.KING_STEP;

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public King(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.KING;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
