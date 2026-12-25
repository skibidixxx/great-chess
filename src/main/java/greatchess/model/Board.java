package greatchess.model;

import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Доска 10×10: какая фигура стоит на каждой клетке. */
public final class Board {

    private final Piece[] cells = new Piece[Square.SIZE * Square.SIZE];
    /** Где стоят короли (чтобы не искать их при каждой проверке шаха). */
    private final Square[] kings = new Square[Color.values().length];

    /** Создаёт пустую доску. */
    public Board() {
    }

    /**
     * Фигура на клетке.
     *
     * @param square клетка
     * @return фигура или {@code null}, если клетка пуста
     */
    public Piece get(Square square) {
        return cells[square.index()];
    }

    /**
     * Ставит фигуру на клетку. То, что стояло там раньше, убирается.
     *
     * @param square клетка
     * @param piece  фигура
     */
    public void put(Square square, Piece piece) {
        Objects.requireNonNull(piece, "piece");
        remove(square);
        cells[square.index()] = piece;
        if (piece.type() == PieceType.KING) {
            kings[piece.color().ordinal()] = square;
        }
    }

    /**
     * Убирает фигуру с клетки.
     *
     * @param square клетка
     * @return убранная фигура или {@code null}, если клетка была пуста
     */
    public Piece remove(Square square) {
        Piece piece = cells[square.index()];
        cells[square.index()] = null;
        if (piece != null && piece.type() == PieceType.KING && square.equals(kings[piece.color().ordinal()])) {
            kings[piece.color().ordinal()] = null;
        }
        return piece;
    }

    /**
     * Клетка короля.
     *
     * @param color цвет
     * @return клетка или {@code null}, если короля на доске нет
     */
    public Square kingSquare(Color color) {
        return kings[color.ordinal()];
    }

    /**
     * Клетки, занятые фигурами одного цвета, в порядке a1…j10.
     *
     * @param color цвет
     * @return новый список клеток
     */
    public List<Square> squaresOf(Color color) {
        List<Square> result = new ArrayList<>();
        for (Square square : Square.all()) {
            Piece piece = get(square);
            if (piece != null && piece.color() == color) {
                result.add(square);
            }
        }
        return result;
    }

    /**
     * Независимая копия доски. Фигуры неизменяемы, поэтому копируются только ссылки.
     *
     * @return копия
     */
    public Board copy() {
        Board copy = new Board();
        System.arraycopy(cells, 0, copy.cells, 0, cells.length);
        System.arraycopy(kings, 0, copy.kings, 0, kings.length);
        return copy;
    }

    /**
     * Бьёт ли хоть одна фигура цвета {@code attacker} клетку {@code target}.
     *
     * @param target   клетка
     * @param attacker цвет нападающих
     * @return true, если клетка под ударом
     */
    public boolean isAttacked(Square target, Color attacker) {
        for (Square from : Square.all()) {
            Piece piece = get(from);
            if (piece != null && piece.color() == attacker && piece.attacks(this, from, target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Под шахом ли король.
     *
     * @param color цвет короля
     * @return true, если король есть и его бьёт соперник
     */
    public boolean isInCheck(Color color) {
        Square king = kingSquare(color);
        return king != null && isAttacked(king, color.opposite());
    }

    /**
     * Строит доску из 10 строк. Первая строка — 10-я горизонталь, символы слева направо — от a до j.
     * Заглавная буква — белая фигура, строчная — чёрная, точка — пустая клетка.
     *
     * @param rows 10 строк по 10 символов
     * @return доска
     * @throws IllegalArgumentException если строки заданы неверно
     */
    public static Board fromRows(List<String> rows) {
        if (rows == null || rows.size() != Square.SIZE) {
            throw new IllegalArgumentException("Нужно ровно 10 строк доски");
        }
        Board board = new Board();
        for (int i = 0; i < Square.SIZE; i++) {
            String row = rows.get(i);
            if (row == null || row.length() != Square.SIZE) {
                throw new IllegalArgumentException("В строке доски должно быть 10 символов: " + row);
            }
            for (int file = 0; file < Square.SIZE; file++) {
                char symbol = row.charAt(file);
                if (symbol != '.') {
                    board.put(Square.of(file, Square.SIZE - 1 - i), Piece.fromSymbol(symbol));
                }
            }
        }
        return board;
    }

    /**
     * Доска в формате {@link #fromRows(List)}.
     *
     * @return 10 строк сверху вниз
     */
    public List<String> toRows() {
        List<String> rows = new ArrayList<>(Square.SIZE);
        for (int rank = Square.SIZE - 1; rank >= 0; rank--) {
            StringBuilder row = new StringBuilder(Square.SIZE);
            for (int file = 0; file < Square.SIZE; file++) {
                Piece piece = get(Square.of(file, rank));
                row.append(piece == null ? '.' : piece.symbol());
            }
            rows.add(row.toString());
        }
        return rows;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Board board && Arrays.equals(cells, board.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(cells);
    }
}
