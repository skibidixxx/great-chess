package greatchess.bot;

import greatchess.game.Game;
import greatchess.game.Move;

/** Игрок-программа: выбирает ход. */
public interface Bot {

    /**
     * Выбирает ход для стороны, чья сейчас очередь.
     *
     * @param game партия (не изменяется)
     * @return допустимый ход
     * @throws IllegalStateException если партия окончена
     */
    Move chooseMove(Game game);
}
