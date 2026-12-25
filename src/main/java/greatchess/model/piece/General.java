package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Генерал: ходит как ферзь (ладья + слон). */
public final class General extends Piece {

    private static final MovementRule MOVEMENT = Movements.STRAIGHT.combine(Movements.DIAGONAL);

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public General(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.GENERAL;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
