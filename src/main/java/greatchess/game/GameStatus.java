package greatchess.game;

/** Состояние партии. */
public enum GameStatus {
    /** Партия идёт. */
    IN_PROGRESS,
    /** Мат чёрным. */
    WHITE_WINS,
    /** Мат белым. */
    BLACK_WINS,
    /** Пат: ходов нет, шаха нет — ничья. */
    STALEMATE,
    /** Ни одна сторона не может поставить мат — ничья. */
    INSUFFICIENT_MATERIAL;

    /**
     * Закончена ли партия.
     *
     * @return true, если ходить больше нельзя
     */
    public boolean isOver() {
        return this != IN_PROGRESS;
    }
}
