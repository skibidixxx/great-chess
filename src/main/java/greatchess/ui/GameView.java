package greatchess.ui;

import greatchess.game.GameEvent;

import java.util.List;

/** Что сессия партии сообщает окну. Интерфейс позволяет проверять логику без Swing. */
interface GameView {

    /** Позиция, выделение или подсветка изменились - перерисовать доску. */
    void positionChanged();

    /**
     * Произошли события партии (ход, взятие, шах, конец).
     *
     * @param events события в порядке появления
     */
    void eventsHappened(List<GameEvent> events);

    /**
     * Короткое сообщение для строки состояния.
     *
     * @param text текст
     */
    void showMessage(String text);

    /**
     * Бот начал или закончил думать: на это время окно блокирует ходы.
     *
     * @param thinking думает ли бот сейчас
     */
    void thinkingChanged(boolean thinking);
}
