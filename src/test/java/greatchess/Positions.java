package greatchess;

import greatchess.model.Board;
import greatchess.model.Square;
import greatchess.model.piece.Piece;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Помощники для тестов: короткая запись позиций. */
public final class Positions {

    private Positions() {
    }

    /** Доска из списка фигур через пробел: "Kf1 ke10 Ra1" (заглавная буква - белые). */
    public static Board board(String pieces) {
        Board board = new Board();
        for (String token : pieces.trim().split("\\s+")) {
            board.put(Square.parse(token.substring(1)), Piece.fromSymbol(token.charAt(0)));
        }
        return board;
    }

    /** Клетка по записи. */
    public static Square sq(String name) {
        return Square.parse(name);
    }

    /** Множество клеток: "a2 a3 b1". */
    public static Set<Square> squares(String names) {
        return Arrays.stream(names.trim().split("\\s+")).map(Square::parse).collect(Collectors.toSet());
    }

    /** Ходы фигуры, стоящей на клетке. */
    public static Set<Square> targets(Board board, String from) {
        return board.get(sq(from)).targets(board, sq(from));
    }
}
