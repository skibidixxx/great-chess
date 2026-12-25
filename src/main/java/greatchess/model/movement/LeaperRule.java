package greatchess.model.movement;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;

import java.util.List;
import java.util.Set;

/** Прыжок на фиксированные смещения (конь, король). Фигуры между клетками не мешают. */
public final class LeaperRule implements MovementRule {

    private final List<Step> jumps;

    /**
     * Создаёт правило прыжка.
     *
     * @param jumps все возможные смещения
     */
    public LeaperRule(List<Step> jumps) {
        this.jumps = List.copyOf(jumps);
    }

    @Override
    public void addTargets(Board board, Square from, Color color, Set<Square> targets) {
        for (Step jump : jumps) {
            int file = from.file() + jump.files();
            int rank = from.rank() + jump.ranks();
            if (Square.isOnBoard(file, rank)) {
                Square target = Square.of(file, rank);
                Piece occupant = board.get(target);
                if (occupant == null || occupant.color() != color) {
                    targets.add(target);
                }
            }
        }
    }

    @Override
    public boolean attacks(Board board, Square from, Color color, Square target) {
        int files = target.file() - from.file();
        int ranks = target.rank() - from.rank();
        for (Step jump : jumps) {
            if (jump.files() == files && jump.ranks() == ranks) {
                return true;
            }
        }
        return false;
    }
}
