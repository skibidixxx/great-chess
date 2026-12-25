package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;

import java.util.ArrayList;
import java.util.List;

/**
 * Генератор ходов. Правила движения берутся у самих фигур (полиморфизм),
 * здесь добавляется только общее правило: свой король не должен остаться под шахом.
 *
 * <p>Методы временно делают ходы прямо на переданной доске и тут же отменяют их,
 * поэтому одну доску нельзя использовать из нескольких потоков одновременно.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Все ходы по правилам движения фигур, без проверки шаха.
     *
     * @param board доска
     * @param side  чей ход
     * @return список ходов в постоянном порядке
     */
    public static List<Move> pseudoLegalMoves(Board board, Color side) {
        List<Move> moves = new ArrayList<>();
        for (Square from : board.squaresOf(side)) {
            for (Square to : board.get(from).targets(board, from)) {
                moves.add(new Move(from, to));
            }
        }
        return moves;
    }

    /**
     * Не останется ли после хода свой король под ударом.
     *
     * @param board доска (после вызова не изменится)
     * @param move  ход по правилам движения фигуры
     * @return true, если ход не открывает своего короля
     */
    public static boolean keepsKingSafe(Board board, Move move) {
        Color side = board.get(move.from()).color();
        MoveCommand command = new MoveCommand(board, move);
        command.execute();
        boolean safe = !board.isInCheck(side);
        command.undo();
        return safe;
    }

    /**
     * Все допустимые ходы.
     *
     * @param board доска
     * @param side  чей ход
     * @return допустимые ходы
     */
    public static List<Move> legalMoves(Board board, Color side) {
        List<Move> moves = pseudoLegalMoves(board, side);
        moves.removeIf(move -> !keepsKingSafe(board, move));
        return moves;
    }

    /**
     * Есть ли хотя бы один допустимый ход (быстрее, чем строить весь список).
     *
     * @param board доска
     * @param side  чей ход
     * @return true, если ход есть
     */
    public static boolean hasLegalMove(Board board, Color side) {
        for (Square from : board.squaresOf(side)) {
            for (Square to : board.get(from).targets(board, from)) {
                if (keepsKingSafe(board, new Move(from, to))) {
                    return true;
                }
            }
        }
        return false;
    }
}
