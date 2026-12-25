package greatchess.ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Точка входа: открывает окно с партией. */
public final class Main {

    private static final int BOT_DELAY_MILLIS = 400;

    private Main() {
    }

    /**
     * Запуск приложения.
     *
     * @param args необязательный путь к сохранённой партии
     */
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Это графическое приложение: нужен дисплей.");
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = createFrame();
            if (args.length > 0) {
                ((GamePanel) frame.getContentPane()).load(Path.of(args[0]));
            }
            frame.setVisible(true);
        });
    }

    /**
     * Собирает главное окно: сессия думает в отдельном потоке, рисует в потоке Swing.
     *
     * @return окно, ещё не показанное
     */
    static JFrame createFrame() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // остаёмся со стандартным видом
        }
        ExecutorService worker = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "bot");
            thread.setDaemon(true);
            return thread;
        });
        GamePanel panel = new GamePanel(view -> {
            GameSession session = new GameSession(view, worker, SwingUtilities::invokeLater);
            session.setBotDelayMillis(BOT_DELAY_MILLIS);
            return session;
        });
        JFrame frame = new JFrame("Великие шахматы 10x10");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setJMenuBar(panel.createMenuBar());
        frame.setContentPane(panel);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                panel.session().close();
                worker.shutdownNow();
            }
        });
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
