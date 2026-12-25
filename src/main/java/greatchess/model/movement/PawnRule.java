package greatchess.model.movement;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;

import java.util.Set;

/**
 * Ход пешки: вперёд на одну пустую клетку, бьёт на одну клетку по диагонали вперёд.
 * Двойного первого хода и взятия на проходе в великих шахматах нет.
 */
public final class PawnRule implements MovementRule {

    @Override
    public void addTargets(Board board, Square from, Color color, Set<Square> targets) {
        int rank = from.rank() + color.forward();
        if (rank < 0 || rank >= Square.SIZE) {
            return;
        }
        Square ahead = Square.of(from.file(), rank);
        if (board.get(ahead) == null) {
            targets.add(ahead);
        }
        for (int side : new int[] {-1, 1}) {
            int file = from.file() + side;
            if (Square.isOnBoard(file, rank)) {
                Square diagonal = Square.of(file, rank);
                Piece occupant = board.get(diagonal);
                if (occupant != null && occupant.color() != color) {
                    targets.add(diagonal);
                }
            }
        }
    }

    @Override
    public boolean attacks(Board board, Square from, Color color, Square target) {
        return target.rank() - from.rank() == color.forward()
                && Math.abs(target.file() - from.file()) == 1;
    }
}
