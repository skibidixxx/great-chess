package greatchess.model.movement;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;

import java.util.List;
import java.util.Set;

/** Движение по прямой на любое расстояние до первой фигуры (ладья, слон). */
public final class SlidingRule implements MovementRule {

    private final List<Step> directions;

    /**
     * Создаёт правило скольжения.
     *
     * @param directions направления (шаг на одну клетку)
     */
    public SlidingRule(List<Step> directions) {
        this.directions = List.copyOf(directions);
    }

    @Override
    public void addTargets(Board board, Square from, Color color, Set<Square> targets) {
        for (Step direction : directions) {
            int file = from.file() + direction.files();
            int rank = from.rank() + direction.ranks();
            while (Square.isOnBoard(file, rank)) {
                Square target = Square.of(file, rank);
                Piece occupant = board.get(target);
                if (occupant != null) {
                    if (occupant.color() != color) {
                        targets.add(target); // взятие
                    }
                    break;
                }
                targets.add(target);
                file += direction.files();
                rank += direction.ranks();
            }
        }
    }

    @Override
    public boolean attacks(Board board, Square from, Color color, Square target) {
        int files = target.file() - from.file();
        int ranks = target.rank() - from.rank();
        for (Step direction : directions) {
            // target = from + distance * direction, где distance >= 1
            int distance = direction.files() != 0 ? files / direction.files() : ranks / direction.ranks();
            if (distance > 0 && direction.files() * distance == files && direction.ranks() * distance == ranks) {
                return isPathClear(board, from, direction, distance);
            }
        }
        return false;
    }

    private static boolean isPathClear(Board board, Square from, Step direction, int distance) {
        for (int i = 1; i < distance; i++) {
            Square between = Square.of(from.file() + i * direction.files(), from.rank() + i * direction.ranks());
            if (board.get(between) != null) {
                return false;
            }
        }
        return true;
    }
}
