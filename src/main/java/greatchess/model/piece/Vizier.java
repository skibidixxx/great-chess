package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Визирь: совмещает ходы слона и коня. */
public final class Vizier extends Piece {

    private static final MovementRule MOVEMENT = Movements.DIAGONAL.combine(Movements.KNIGHT_JUMP);

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public Vizier(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.VIZIER;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
