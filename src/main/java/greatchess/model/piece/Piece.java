package greatchess.model.piece;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.movement.MovementRule;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Фигура. Неизменяема и не знает, где стоит: хранит цвет и отдаёт своё правило движения.
 * Конкретные фигуры отличаются только методами {@link #type()} и {@link #movement()}.
 */
public abstract class Piece {

    private final Color color;

    /**
     * Создаёт фигуру.
     *
     * @param color цвет
     */
    protected Piece(Color color) {
        this.color = Objects.requireNonNull(color, "color");
    }

    /**
     * Цвет фигуры.
     *
     * @return цвет
     */
    public final Color color() {
        return color;
    }

    /**
     * Вид фигуры.
     *
     * @return вид
     */
    public abstract PieceType type();

    /**
     * Правило движения этой фигуры.
     *
     * @return правило
     */
    public abstract MovementRule movement();

    /**
     * Клетки, куда фигура может пойти (без учёта шаха).
     *
     * @param board доска
     * @param from  где стоит фигура
     * @return клетки в постоянном порядке
     */
    public final Set<Square> targets(Board board, Square from) {
        Set<Square> targets = new LinkedHashSet<>();
        movement().addTargets(board, from, color, targets);
        return targets;
    }

    /**
     * Бьёт ли фигура клетку.
     *
     * @param board  доска
     * @param from   где стоит фигура
     * @param target проверяемая клетка
     * @return true, если клетка под ударом
     */
    public final boolean attacks(Board board, Square from, Square target) {
        return movement().attacks(board, from, color, target);
    }

    /**
     * Какая фигура окажется на доске, когда эта фигура придёт на клетку.
     * Обычно это она сама; пешка переопределяет метод для превращения.
     *
     * @param to клетка, куда пришла фигура
     * @return фигура после хода
     */
    public Piece arrivingAt(Square to) {
        return this;
    }

    /**
     * Буква фигуры: заглавная для белых, строчная для чёрных.
     *
     * @return буква
     */
    public final char symbol() {
        char symbol = type().symbol();
        return color == Color.WHITE ? symbol : Character.toLowerCase(symbol);
    }

    /**
     * Фигура по букве: заглавная — белая, строчная — чёрная.
     *
     * @param symbol буква
     * @return фигура
     * @throws IllegalArgumentException если такой буквы нет
     */
    public static Piece fromSymbol(char symbol) {
        Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
        return PieceType.bySymbol(symbol).create(color);
    }

    @Override
    public final boolean equals(Object other) {
        return this == other || other instanceof Piece piece && type() == piece.type() && color == piece.color;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(type(), color);
    }

    @Override
    public String toString() {
        return String.valueOf(symbol());
    }
}
