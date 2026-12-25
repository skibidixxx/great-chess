package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Партия: позиция, очередь хода, журнал ходов и результат.
 * Позиция меняется только через ходы; наружу отдаются копии.
 */
public final class Game {

    private final Board startBoard;
    private final Color startSide;
    private final Board board;
    /** Выполненные команды: последняя — на вершине стека. */
    private final Deque<MoveCommand> history = new ArrayDeque<>();
    private Color sideToMove;
    private GameStatus status;

    /** Новая партия из начальной расстановки, ходят белые. */
    public Game() {
        this(StandardSetup.board(), Color.WHITE);
    }

    /**
     * Партия из произвольной позиции.
     *
     * @param position доска (копируется)
     * @param side     чей ход
     * @throws IllegalArgumentException если такая позиция невозможна
     */
    public Game(Board position, Color side) {
        Objects.requireNonNull(side, "side");
        validate(position, side);
        this.startBoard = position.copy();
        this.startSide = side;
        this.board = position.copy();
        this.sideToMove = side;
        this.status = evaluateStatus();
    }

    /**
     * Делает ход.
     *
     * @param move ход
     * @return что произошло: ход, взятие, превращение, шах, конец партии
     * @throws IllegalMoveException если ход недопустим
     */
    public List<GameEvent> makeMove(Move move) {
        checkLegal(move);
        MoveCommand command = new MoveCommand(board, move);
        command.execute();
        history.push(command);
        Color mover = sideToMove;
        sideToMove = sideToMove.opposite();
        status = evaluateStatus();

        List<GameEvent> events = new ArrayList<>();
        events.add(new GameEvent.MoveMade(history.size(), mover, command.movedPiece().type(), move));
        command.captured().ifPresent(piece ->
                events.add(new GameEvent.PieceCaptured(piece.color(), piece.type(), move.to())));
        if (command.isPromotion()) {
            events.add(new GameEvent.PawnPromoted(mover, move.to()));
        }
        if (status.isOver()) {
            events.add(new GameEvent.GameEnded(status));
        } else if (board.isInCheck(sideToMove)) {
            events.add(new GameEvent.Check(sideToMove));
        }
        return events;
    }

    /**
     * Отменяет последний ход.
     *
     * @return событие об отмене
     * @throws IllegalStateException если ходов ещё не было
     */
    public List<GameEvent> undo() {
        if (history.isEmpty()) {
            throw new IllegalStateException("Нет ходов для отмены");
        }
        MoveCommand command = history.pop();
        command.undo();
        sideToMove = sideToMove.opposite();
        status = evaluateStatus();
        return List.of(new GameEvent.MoveUndone(command.move()));
    }

    /**
     * Есть ли что отменять.
     *
     * @return true, если сделан хотя бы один ход
     */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    private void checkLegal(Move move) {
        if (status.isOver()) {
            throw new IllegalMoveException("Партия уже окончена");
        }
        Piece piece = board.get(move.from());
        if (piece == null) {
            throw new IllegalMoveException("На клетке " + move.from() + " нет фигуры");
        }
        if (piece.color() != sideToMove) {
            throw new IllegalMoveException("Сейчас ходят " + (sideToMove == Color.WHITE ? "белые" : "чёрные"));
        }
        if (!piece.targets(board, move.from()).contains(move.to())) {
            throw new IllegalMoveException("Эта фигура так не ходит: " + move);
        }
        if (!MoveGenerator.keepsKingSafe(board, move)) {
            throw new IllegalMoveException("После хода " + move + " король остаётся под шахом");
        }
    }

    private GameStatus evaluateStatus() {
        if (!MoveGenerator.hasLegalMove(board, sideToMove)) {
            if (!board.isInCheck(sideToMove)) {
                return GameStatus.STALEMATE;
            }
            return sideToMove == Color.WHITE ? GameStatus.BLACK_WINS : GameStatus.WHITE_WINS;
        }
        if (DrawRules.isInsufficientMaterial(board)) {
            return GameStatus.INSUFFICIENT_MATERIAL;
        }
        return GameStatus.IN_PROGRESS;
    }

    private static void validate(Board board, Color side) {
        for (Color color : Color.values()) {
            int kings = 0;
            for (Square square : board.squaresOf(color)) {
                PieceType type = board.get(square).type();
                if (type == PieceType.KING) {
                    kings++;
                }
                if (type == PieceType.PAWN && square.rank() == color.lastRank()) {
                    throw new IllegalArgumentException("Пешка не может стоять на последней горизонтали: " + square);
                }
            }
            if (kings != 1) {
                throw new IllegalArgumentException("У каждой стороны должен быть ровно один король");
            }
        }
        if (board.isInCheck(side.opposite())) {
            throw new IllegalArgumentException("Невозможная позиция: король стороны, которая не ходит, под шахом");
        }
    }

    /**
     * Копия текущей позиции.
     *
     * @return доска
     */
    public Board board() {
        return board.copy();
    }

    /**
     * Фигура на клетке.
     *
     * @param square клетка
     * @return фигура или {@code null}
     */
    public Piece pieceAt(Square square) {
        return board.get(square);
    }

    /**
     * Чей ход.
     *
     * @return цвет
     */
    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * Состояние партии.
     *
     * @return состояние
     */
    public GameStatus status() {
        return status;
    }

    /**
     * Под шахом ли сторона, которая сейчас ходит.
     *
     * @return true при шахе
     */
    public boolean isCheck() {
        return board.isInCheck(sideToMove);
    }

    /**
     * Допустимые ходы. Если партия окончена, ходов нет.
     *
     * @return список ходов
     */
    public List<Move> legalMoves() {
        return status.isOver() ? List.of() : MoveGenerator.legalMoves(board, sideToMove);
    }

    /**
     * Журнал ходов от первого к последнему.
     *
     * @return копия списка ходов
     */
    public List<Move> moves() {
        List<Move> moves = new ArrayList<>(history.size());
        Iterator<MoveCommand> oldestFirst = history.descendingIterator();
        while (oldestFirst.hasNext()) {
            moves.add(oldestFirst.next().move());
        }
        return moves;
    }

    /**
     * Позиция, с которой началась партия.
     *
     * @return копия доски
     */
    public Board startBoard() {
        return startBoard.copy();
    }

    /**
     * Кто ходил первым.
     *
     * @return цвет
     */
    public Color startSide() {
        return startSide;
    }
}
