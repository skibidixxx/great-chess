package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Боевая машина: совмещает ходы ладьи и коня. */
public final class WarMachine extends Piece {

    private static final MovementRule MOVEMENT = Movements.STRAIGHT.combine(Movements.KNIGHT_JUMP);

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public WarMachine(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.WAR_MACHINE;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
