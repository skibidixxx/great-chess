package greatchess.bot;

import greatchess.game.DrawRules;
import greatchess.game.Move;
import greatchess.game.MoveCommand;
import greatchess.game.MoveGenerator;
import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;

import java.util.Comparator;
import java.util.List;

/**
 * Негамакс с альфа-бета отсечением. Ходы делаются и отменяются на одной доске
 * командой {@link MoveCommand}, поэтому доску не нужно копировать в каждом узле.
 */
final class AlphaBeta {

    /** Оценка мата. Мат в меньшее число ходов ценится выше. */
    static final int MATE = 1_000_000;
    /** Больше любой возможной оценки. */
    static final int INFINITY = 10 * MATE;

    private AlphaBeta() {
    }

    /** Счётчик просмотренных позиций (свой у каждой задачи, поэтому без синхронизации). */
    static final class Counter {
        long nodes;
    }

    /**
     * Оценка позиции для стороны {@code side} при лучшей игре обеих сторон.
     *
     * @param depth сколько полуходов ещё перебирать
     * @param alpha эту оценку мы уже умеем получить
     * @param beta  лучше этого соперник не позволит
     * @param ply   сколько полуходов сделано от начала перебора
     */
    static int negamax(Board board, Color side, int depth, int alpha, int beta, int ply, Counter counter) {
        counter.nodes++;
        if (DrawRules.isInsufficientMaterial(board)) {
            return 0;
        }
        if (depth == 0) {
            if (!MoveGenerator.hasLegalMove(board, side)) {
                return board.isInCheck(side) ? ply - MATE : 0;
            }
            return Evaluator.evaluate(board, side);
        }
        boolean hasMoves = false;
        for (Move move : orderedMoves(board, side)) {
            MoveCommand command = new MoveCommand(board, move);
            command.execute();
            if (board.isInCheck(side)) { // недопустимый ход: свой король под ударом
                command.undo();
                continue;
            }
            hasMoves = true;
            int score = -negamax(board, side.opposite(), depth - 1, -beta, -alpha, ply + 1, counter);
            command.undo();
            if (score >= beta) {
                return score; // отсечение: соперник сюда не пойдёт
            }
            alpha = Math.max(alpha, score);
        }
        if (!hasMoves) {
            return board.isInCheck(side) ? ply - MATE : 0; // мат или пат
        }
        return alpha;
    }

    /**
     * Ходы по правилам движения, сначала взятия ценных фигур дешёвыми и превращения:
     * так отсечений получается намного больше. Сортировка устойчивая — порядок всегда один и тот же.
     */
    static List<Move> orderedMoves(Board board, Color side) {
        List<Move> moves = MoveGenerator.pseudoLegalMoves(board, side);
        moves.sort(Comparator.comparingInt((Move move) -> priority(board, move)).reversed());
        return moves;
    }

    private static int priority(Board board, Move move) {
        Piece attacker = board.get(move.from());
        Piece victim = board.get(move.to());
        int priority = 0;
        if (victim != null) {
            priority += 10 * Evaluator.value(victim.type()) - Evaluator.value(attacker.type()) + 1;
        }
        if (attacker.arrivingAt(move.to()) != attacker) {
            priority += 10 * Evaluator.value(PieceType.GENERAL);
        }
        return priority;
    }
}
