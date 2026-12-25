package greatchess.game;

import greatchess.model.Square;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ход: откуда и куда. Пешка превращается только в генерала, поэтому выбирать фигуру не нужно.
 *
 * @param from откуда
 * @param to   куда
 */
public record Move(Square from, Square to) {

    private static final Pattern NOTATION =
            Pattern.compile("([a-j](?:10|[1-9]))\\s*[-x:]?\\s*([a-j](?:10|[1-9]))");

    /**
     * Проверяет, что обе клетки заданы.
     *
     * @param from откуда
     * @param to   куда
     */
    public Move {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Разбирает ход: {@code e3-e4}, {@code e3e4}, {@code e3 e4} или {@code e3xe4}.
     *
     * @param text запись хода
     * @return ход
     * @throws IllegalArgumentException если запись неверна
     */
    public static Move parse(String text) {
        Matcher matcher = NOTATION.matcher(String.valueOf(text).trim().toLowerCase(Locale.ROOT));
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Непонятный ход: " + text + " (пример: e3-e4)");
        }
        return new Move(Square.parse(matcher.group(1)), Square.parse(matcher.group(2)));
    }

    @Override
    public String toString() {
        return from + "-" + to;
    }
}
