package greatchess.model.movement;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;

import java.util.List;
import java.util.Set;

/**
 * Составное правило (паттерн «Компоновщик»): фигура ходит по любому из вложенных правил.
 * Так получаются генерал, жираф, визирь и боевая машина — без копирования кода.
 */
public final class CompositeRule implements MovementRule {

    private final List<MovementRule> parts;

    /**
     * Создаёт составное правило.
     *
     * @param parts вложенные правила
     */
    public CompositeRule(List<MovementRule> parts) {
        this.parts = List.copyOf(parts);
    }

    @Override
    public void addTargets(Board board, Square from, Color color, Set<Square> targets) {
        for (MovementRule part : parts) {
            part.addTargets(board, from, color, targets);
        }
    }

    @Override
    public boolean attacks(Board board, Square from, Color color, Square target) {
        for (MovementRule part : parts) {
            if (part.attacks(board, from, color, target)) {
                return true;
            }
        }
        return false;
    }
}
