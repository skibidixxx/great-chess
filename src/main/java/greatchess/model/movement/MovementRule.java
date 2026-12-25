package greatchess.model.movement;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;

import java.util.List;
import java.util.Set;

/**
 * Правило движения фигуры: куда она может пойти и какие клетки бьёт.
 * Шах здесь не учитывается — это делает генератор ходов.
 */
public interface MovementRule {

    /**
     * Добавляет клетки, куда может пойти фигура.
     *
     * @param board   доска
     * @param from    где стоит фигура
     * @param color   цвет фигуры
     * @param targets сюда добавляются найденные клетки
     */
    void addTargets(Board board, Square from, Color color, Set<Square> targets);

    /**
     * Бьёт ли фигура клетку.
     *
     * @param board  доска
     * @param from   где стоит фигура
     * @param color  цвет фигуры
     * @param target проверяемая клетка
     * @return true, если клетка под ударом этой фигуры
     */
    boolean attacks(Board board, Square from, Color color, Square target);

    /**
     * Составное правило: «ходит как это или как другое».
     *
     * @param other второе правило
     * @return объединение двух правил
     */
    default MovementRule combine(MovementRule other) {
        return new CompositeRule(List.of(this, other));
    }
}
