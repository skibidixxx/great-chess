package greatchess.game;

import greatchess.model.Board;
import greatchess.model.piece.Piece;

import java.util.Objects;
import java.util.Optional;

/**
 * Ход на доске как команда. Запоминает всё нужное для отмены: кто ходил, кого взяли.
 * Сам по себе не проверяет правила — это делают {@link MoveGenerator} и партия.
 */
public final class MoveCommand implements Command {

    private final Board board;
    private final Move move;
    private Piece moved;
    private Piece captured;
    private boolean promotion;
    private boolean executed;

    /**
     * Создаёт команду.
     *
     * @param board доска, на которой делается ход
     * @param move  ход
     */
    public MoveCommand(Board board, Move move) {
        this.board = Objects.requireNonNull(board, "board");
        this.move = Objects.requireNonNull(move, "move");
    }

    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Команда уже выполнена: " + move);
        }
        moved = board.get(move.from());
        if (moved == null) {
            throw new IllegalStateException("Нет фигуры на клетке " + move.from());
        }
        captured = board.remove(move.to());
        board.remove(move.from());
        Piece arrived = moved.arrivingAt(move.to());
        promotion = arrived != moved;
        board.put(move.to(), arrived);
        executed = true;
    }

    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Нечего отменять: команда не выполнялась");
        }
        board.remove(move.to());
        board.put(move.from(), moved);
        if (captured != null) {
            board.put(move.to(), captured);
        }
        executed = false;
    }

    /**
     * Ход этой команды.
     *
     * @return ход
     */
    public Move move() {
        return move;
    }

    /**
     * Фигура, которая ходила (до возможного превращения).
     *
     * @return фигура или {@code null}, если команда ещё не выполнялась
     */
    public Piece movedPiece() {
        return moved;
    }

    /**
     * Взятая фигура.
     *
     * @return фигура, если ход был взятием
     */
    public Optional<Piece> captured() {
        return Optional.ofNullable(captured);
    }

    /**
     * Было ли превращение пешки.
     *
     * @return true, если пешка стала генералом
     */
    public boolean isPromotion() {
        return promotion;
    }
}
