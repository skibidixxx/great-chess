package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Жираф: совмещает ходы ферзя и коня — самая сильная фигура. */
public final class Giraffe extends Piece {

    private static final MovementRule MOVEMENT = Movements.STRAIGHT
            .combine(Movements.DIAGONAL)
            .combine(Movements.KNIGHT_JUMP);

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    public Giraffe(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.GIRAFFE;
    }

    @Override
    public MovementRule movement() {
        return MOVEMENT;
    }
}
