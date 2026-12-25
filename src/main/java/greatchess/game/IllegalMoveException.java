package greatchess.game;

/** Недопустимый ход. */
public class IllegalMoveException extends RuntimeException {

    /**
     * Создаёт исключение.
     *
     * @param message почему ход недопустим
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
