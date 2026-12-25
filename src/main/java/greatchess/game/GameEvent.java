package greatchess.game;

import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.PieceType;

/**
 * Событие партии. Механика ничего не печатает, а возвращает события;
 * как их показать — решает слой вывода.
 */
public sealed interface GameEvent {

    /**
     * Сделан ход.
     *
     * @param ply   номер полухода, начиная с 1
     * @param color кто ходил
     * @param piece какая фигура
     * @param move  ход
     */
    record MoveMade(int ply, Color color, PieceType piece, Move move) implements GameEvent {
    }

    /**
     * Взята фигура.
     *
     * @param color  цвет взятой фигуры
     * @param piece  вид взятой фигуры
     * @param square клетка
     */
    record PieceCaptured(Color color, PieceType piece, Square square) implements GameEvent {
    }

    /**
     * Пешка превратилась в генерала.
     *
     * @param color  цвет
     * @param square клетка
     */
    record PawnPromoted(Color color, Square square) implements GameEvent {
    }

    /**
     * Шах.
     *
     * @param kingColor чей король под шахом
     */
    record Check(Color kingColor) implements GameEvent {
    }

    /**
     * Партия окончена.
     *
     * @param result итог
     */
    record GameEnded(GameStatus result) implements GameEvent {
    }

    /**
     * Ход отменён.
     *
     * @param move отменённый ход
     */
    record MoveUndone(Move move) implements GameEvent {
    }
}
