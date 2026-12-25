package greatchess.ui;

import greatchess.game.GameEvent;
import greatchess.storage.SaveFormatException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

/**
 * Главная панель: доска слева, справа состояние партии, кнопки и журнал ходов.
 * Реализует {@link GameView}, поэтому сессия сообщает ей обо всех изменениях.
 */
final class GamePanel extends JPanel implements GameView {

    private static final String PAUSE = "Пауза";
    private static final String RESUME = "Продолжить";
    private static final String THINKING = "Бот думает...";

    private final GameSession session;
    private final BoardPanel board = new BoardPanel();
    private final JLabel status = new JLabel();
    private final JLabel evaluation = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final JTextArea log = new JTextArea();
    private final JButton undoButton = new JButton("Отменить ход");
    private final JButton hintButton = new JButton("Подсказка");
    private final JButton pauseButton = new JButton(PAUSE);
    /** Создаётся при первом обращении: диалог выбора файла не нужен в тестах без экрана. */
    private JFileChooser chooser;

    /**
     * Создаёт панель; сессия создаётся снаружи, чтобы в тестах подставить синхронные потоки.
     *
     * @param sessionFactory создаёт сессию для этого представления
     */
    GamePanel(java.util.function.Function<GameView, GameSession> sessionFactory) {
        super(new BorderLayout(8, 8));
        session = sessionFactory.apply(this);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        board.setSquareListener(session::clickSquare);
        add(board, BorderLayout.CENTER);
        add(sidePanel(), BorderLayout.EAST);
        message.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        add(message, BorderLayout.SOUTH);
        positionChanged();
    }

    GameSession session() {
        return session;
    }

    BoardPanel board() {
        return board;
    }

    String statusText() {
        return status.getText();
    }

    String messageText() {
        return message.getText();
    }

    String logText() {
        return log.getText();
    }

    private JPanel sidePanel() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(300, 0));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 15f));
        status.setAlignmentX(LEFT_ALIGNMENT);
        side.add(status);
        evaluation.setAlignmentX(LEFT_ALIGNMENT);
        side.add(evaluation);
        side.add(Box.createVerticalStrut(8));

        JPanel buttons = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        JButton newGame = new JButton("Новая партия");
        newGame.addActionListener(e -> newGame());
        buttons.add(newGame);
        undoButton.addActionListener(e -> session.undo());
        buttons.add(undoButton);
        hintButton.addActionListener(e -> session.requestHint());
        buttons.add(hintButton);
        pauseButton.addActionListener(e -> togglePause());
        buttons.add(pauseButton);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, buttons.getPreferredSize().height));
        side.add(buttons);
        side.add(Box.createVerticalStrut(8));

        JLabel logTitle = new JLabel("Журнал партии");
        logTitle.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logTitle);
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(log);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        side.add(scroll);
        return side;
    }

    /**
     * Строка меню окна.
     *
     * @return меню
     */
    JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu game = new JMenu("Партия");
        game.add(item("Новая партия...", KeyEvent.VK_N, this::newGame));
        game.add(item("Загрузить...", KeyEvent.VK_O, this::load));
        game.add(item("Сохранить...", KeyEvent.VK_S, this::save));
        game.add(item("Повтор партии по журналу...", KeyEvent.VK_R, this::replay));
        game.addSeparator();
        game.add(item("Выход", KeyEvent.VK_Q, this::exit));
        bar.add(game);

        JMenu move = new JMenu("Ход");
        move.add(item("Отменить ход", KeyEvent.VK_Z, session::undo));
        move.add(item("Подсказка", KeyEvent.VK_H, session::requestHint));
        move.add(item("Пауза / продолжить партию ботов", KeyEvent.VK_P, this::togglePause));
        bar.add(move);

        JMenu view = new JMenu("Вид");
        view.add(item("Перевернуть доску", KeyEvent.VK_F, () -> board.setFlipped(!board.isFlipped())));
        bar.add(view);

        JMenu tools = new JMenu("Инструменты");
        tools.add(item("Замер скорости перебора...", KeyEvent.VK_B, this::benchmark));
        bar.add(tools);

        JMenu help = new JMenu("Справка");
        help.add(item("Правила", KeyEvent.VK_F1, this::rules));
        help.add(item("О программе", 0, this::about));
        bar.add(help);
        return bar;
    }

    private static JMenuItem item(String title, int key, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        if (key == KeyEvent.VK_F1) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, 0));
        } else if (key != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, KeyEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(e -> action.run());
        return item;
    }

    // ---- действия -----------------------------------------------------------------------

    private void newGame() {
        GameSettings settings = new NewGameDialog(session.settings()).show(this);
        if (settings != null) {
            log.setText("");
            session.newGame(settings);
        }
    }

    private void togglePause() {
        if (session.isPaused()) {
            session.resume();
        } else {
            session.pause();
        }
        pauseButton.setText(session.isPaused() ? RESUME : PAUSE);
    }

    private JFileChooser chooser() {
        if (chooser == null) {
            chooser = new JFileChooser(Path.of("").toAbsolutePath().toFile());
            chooser.setFileFilter(new FileNameExtensionFilter("Партия великих шахмат (*.json)", "json"));
        }
        return chooser;
    }

    private void save() {
        chooser().setDialogTitle("Сохранить партию");
        if (chooser().showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser().getSelectedFile().toPath();
        if (!file.getFileName().toString().endsWith(".json")) {
            file = file.resolveSibling(file.getFileName() + ".save.json");
        }
        try {
            session.save(file);
        } catch (IOException | IllegalStateException e) {
            error("Не удалось сохранить: " + e.getMessage());
        }
    }

    private void load() {
        chooser().setDialogTitle("Загрузить партию");
        if (chooser().showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            load(chooser().getSelectedFile().toPath());
        }
    }

    /**
     * Загружает партию из файла, сообщая об ошибках в окне.
     *
     * @param file файл
     */
    void load(Path file) {
        try {
            log.setText("");
            session.load(file);
        } catch (NoSuchFileException e) {
            error("Нет такого файла: " + e.getFile());
        } catch (SaveFormatException e) {
            error("Файл партии испорчен: " + e.getMessage());
        } catch (IOException e) {
            error("Не удалось прочитать файл: " + e.getMessage());
        }
    }

    private void replay() {
        chooser().setDialogTitle("Повтор партии");
        if (chooser().showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ReplayPanel.showDialog(window(), chooser().getSelectedFile().toPath());
            } catch (IOException e) {
                error("Не удалось открыть партию: " + e.getMessage());
            }
        }
    }

    private void benchmark() {
        BenchmarkPanel.showDialog(window(), session.settings());
    }

    private void rules() {
        JTextArea text = new JTextArea(RulesText.RULES);
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Правила", JOptionPane.PLAIN_MESSAGE);
    }

    private void about() {
        JOptionPane.showMessageDialog(this,
                "Великие шахматы 10x10\nЗадание по ООП на Java, вариант 27.\n"
                        + "Картинки фигур: набор Cburnett (CC BY-SA 3.0) и три фигуры в том же стиле.",
                "О программе", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exit() {
        session.close();
        Window window = window();
        if (window != null) {
            window.dispose();
        }
    }

    private Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void error(String text) {
        showMessage(text);
        JOptionPane.showMessageDialog(this, text, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    // ---- GameView -----------------------------------------------------------------------

    @Override
    public void positionChanged() {
        board.setPosition(session.game().board());
        board.setSelected(session.selected());
        board.setTargets(session.targets());
        board.setLastMove(session.lastMove());
        board.setHint(session.hint());
        board.setCheckedKing(session.checkedKing());
        status.setText(session.statusText());
        evaluation.setText(String.format("Оценка позиции для белых: %+.2f", session.evaluation() / 100.0));
        pauseButton.setText(session.isPaused() ? RESUME : PAUSE);
        pauseButton.setEnabled(!session.settings().hasHuman() && !session.game().status().isOver());
        undoButton.setEnabled(session.game().canUndo());
        hintButton.setEnabled(!session.game().status().isOver());
    }

    @Override
    public void eventsHappened(List<GameEvent> events) {
        for (GameEvent event : events) {
            log.append(Text.describe(event) + System.lineSeparator());
        }
        log.setCaretPosition(log.getDocument().getLength());
    }

    @Override
    public void showMessage(String text) {
        message.setText(text);
    }

    @Override
    public void thinkingChanged(boolean thinking) {
        setCursor(thinking ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR)
                : java.awt.Cursor.getDefaultCursor());
        if (thinking) {
            message.setText(THINKING);
        } else if (THINKING.equals(message.getText())) {
            message.setText(" ");
        }
    }

    /** Удобный доступ для тестов: компонент, на который приходят щелчки. */
    Component clickTarget() {
        return board;
    }
}
