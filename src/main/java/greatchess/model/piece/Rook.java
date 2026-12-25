package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Ладья: по вертикалям и горизонталям. */
public final class Rook extends Piece {

    private static final MovementRule MOVEMENT = Movements.STRAIGHT;

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public Rook(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.ROOK;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
