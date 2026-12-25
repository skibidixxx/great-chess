package greatchess.model;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

/**
 * Клетка доски 10×10.
 *
 * @param file вертикаль: 0 — это a, 9 — это j
 * @param rank горизонталь: 0 — это 1-я, 9 — это 10-я
 */
public record Square(int file, int rank) {

    /** Длина стороны доски. */
    public static final int SIZE = 10;

    private static final Pattern NOTATION = Pattern.compile("([a-j])(10|[1-9])");

    private static final List<Square> ALL = IntStream.range(0, SIZE * SIZE)
            .mapToObj(i -> new Square(i % SIZE, i / SIZE))
            .toList();

    /**
     * Создаёт клетку и проверяет, что она лежит на доске.
     *
     * @param file вертикаль от 0 до 9
     * @param rank горизонталь от 0 до 9
     * @throws IllegalArgumentException если координаты вне доски
     */
    public Square {
        if (!isOnBoard(file, rank)) {
            throw new IllegalArgumentException("Клетка вне доски: " + file + ", " + rank);
        }
    }

    /**
     * Лежат ли координаты внутри доски.
     *
     * @param file вертикаль
     * @param rank горизонталь
     * @return true, если такая клетка есть
     */
    public static boolean isOnBoard(int file, int rank) {
        return file >= 0 && file < SIZE && rank >= 0 && rank < SIZE;
    }

    /**
     * Клетка по координатам. Все 100 клеток созданы заранее, новые объекты не нужны.
     *
     * @param file вертикаль от 0 до 9
     * @param rank горизонталь от 0 до 9
     * @return клетка
     * @throws IllegalArgumentException если координаты вне доски
     */
    public static Square of(int file, int rank) {
        if (!isOnBoard(file, rank)) {
            throw new IllegalArgumentException("Клетка вне доски: " + file + ", " + rank);
        }
        return ALL.get(rank * SIZE + file);
    }

    /**
     * Все клетки доски по порядку: a1, b1, …, j1, a2, …, j10.
     *
     * @return неизменяемый список из 100 клеток
     */
    public static List<Square> all() {
        return ALL;
    }

    /**
     * Разбирает запись клетки, например {@code e4} или {@code j10}.
     *
     * @param text запись клетки
     * @return клетка
     * @throws IllegalArgumentException если запись неверна
     */
    public static Square parse(String text) {
        Matcher matcher = NOTATION.matcher(String.valueOf(text).trim().toLowerCase(Locale.ROOT));
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Неверная запись клетки: " + text);
        }
        return of(matcher.group(1).charAt(0) - 'a', Integer.parseInt(matcher.group(2)) - 1);
    }

    /**
     * Номер клетки в порядке {@link #all()}.
     *
     * @return число от 0 до 99
     */
    public int index() {
        return rank * SIZE + file;
    }

    /**
     * Цвет поля: a1 — тёмное.
     *
     * @return true для светлого поля
     */
    public boolean isLight() {
        return (file + rank) % 2 != 0;
    }

    @Override
    public String toString() {
        return String.valueOf((char) ('a' + file)) + (rank + 1);
    }
}
