package greatchess.model.piece;

import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.movement.MovementRule;
import greatchess.model.movement.Movements;

/** Пешка: вперёд на одну клетку; на последней горизонтали превращается в генерала. */
public final class Pawn extends Piece {

    /**
     * Создаёт пешку.
     *
     * @param color цвет
     */
    public Pawn(Color color) {
        super(color);
    }

    @Override
    public PieceType type() {
        return PieceType.PAWN;
    }

    @Override
    public MovementRule movement() {
        return Movements.PAWN;
    }

    @Override
    public Piece arrivingAt(Square to) {
        return to.rank() == color().lastRank() ? new General(color()) : this;
    }
}
