package greatchess.model.movement;

import java.util.List;

/** Базовые правила движения, из которых собираются все фигуры. */
public final class Movements {

    /** Ход короля: на соседнюю клетку. */
    public static final MovementRule KING_STEP = new LeaperRule(List.of(
            new Step(-1, -1), new Step(0, -1), new Step(1, -1), new Step(-1, 0),
            new Step(1, 0), new Step(-1, 1), new Step(0, 1), new Step(1, 1)));

    /** Прыжок коня. */
    public static final MovementRule KNIGHT_JUMP = new LeaperRule(List.of(
            new Step(1, 2), new Step(2, 1), new Step(2, -1), new Step(1, -2),
            new Step(-1, -2), new Step(-2, -1), new Step(-2, 1), new Step(-1, 2)));

    /** Скольжение по вертикалям и горизонталям (ладья). */
    public static final MovementRule STRAIGHT = new SlidingRule(List.of(
            new Step(0, 1), new Step(1, 0), new Step(0, -1), new Step(-1, 0)));

    /** Скольжение по диагоналям (слон). */
    public static final MovementRule DIAGONAL = new SlidingRule(List.of(
            new Step(1, 1), new Step(1, -1), new Step(-1, -1), new Step(-1, 1)));

    /** Ход пешки. */
    public static final MovementRule PAWN = new PawnRule();

    private Movements() {
    }
}
