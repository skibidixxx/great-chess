package greatchess.ui;

import greatchess.bot.PlayerType;
import greatchess.game.GameEvent;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executor;

/** Заглушки для проверки интерфейса без экрана и без настоящих потоков. */
final class Fakes {

    private Fakes() {
    }

    /** Исполнитель, который копит задачи и выполняет их только по команде теста. */
    static final class ManualExecutor implements Executor {
        private final Deque<Runnable> tasks = new ArrayDeque<>();

        @Override
        public void execute(Runnable task) {
            tasks.add(task);
        }

        int pending() {
            return tasks.size();
        }

        /** Выполнить одну задачу. */
        boolean runNext() {
            Runnable task = tasks.poll();
            if (task == null) {
                return false;
            }
            task.run();
            return true;
        }

        /** Выполнять, пока задачи не кончатся (не больше limit, чтобы тест не завис). */
        int runAll(int limit) {
            int done = 0;
            while (done < limit && runNext()) {
                done++;
            }
            return done;
        }
    }

    /** Представление, которое всё запоминает. */
    static final class RecordingView implements GameView {
        int repaints;
        final List<GameEvent> events = new ArrayList<>();
        final List<String> messages = new ArrayList<>();
        final List<Boolean> thinking = new ArrayList<>();

        @Override
        public void positionChanged() {
            repaints++;
        }

        @Override
        public void eventsHappened(List<GameEvent> happened) {
            events.addAll(happened);
        }

        @Override
        public void showMessage(String text) {
            messages.add(text);
        }

        @Override
        public void thinkingChanged(boolean value) {
            thinking.add(value);
        }

        String lastMessage() {
            return messages.isEmpty() ? "" : messages.get(messages.size() - 1);
        }
    }

    /** Сессия с ручным исполнителем: ходы ботов делаются только по команде теста. */
    static GameSession session(GameView view, ManualExecutor executor) {
        return new GameSession(view, executor, Runnable::run);
    }

    /** Настройки партии независимо от того, какие параметры уже есть. */
    static GameSettings settings(PlayerType white, PlayerType black, long seed) {
        return new GameSettings(white, black, 1, 1, seed);
    }

    /** Без экрана {@code validate()} ничего не делает, поэтому раскладываем вручную. */
    static void layout(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layout(child);
            }
        }
    }
}
