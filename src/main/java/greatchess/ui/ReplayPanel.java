package greatchess.ui;

import greatchess.game.GameEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Окно повтора партии: доска, кнопки «в начало / назад / вперёд / в конец» и журнал. */
final class ReplayPanel extends JPanel {

    private final ReplayModel model;
    private final BoardPanel board = new BoardPanel();
    private final JLabel status = new JLabel();
    private final JTextArea log = new JTextArea();
    private final JButton start = new JButton("|<");
    private final JButton back = new JButton("<");
    private final JButton forward = new JButton(">");
    private final JButton end = new JButton(">|");

    ReplayPanel(ReplayModel model) {
        super(new BorderLayout(8, 8));
        this.model = model;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(board, BorderLayout.CENTER);

        JPanel side = new JPanel(new BorderLayout(4, 4));
        side.setPreferredSize(new Dimension(280, 0));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 14f));
        side.add(status, BorderLayout.NORTH);
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        side.add(new JScrollPane(log), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        start.addActionListener(e -> {
            model.toStart();
            log.setText("");
            refresh();
        });
        back.addActionListener(e -> {
            model.back();
            trimLog();
            refresh();
        });
        forward.addActionListener(e -> {
            append(model.forward());
            refresh();
        });
        end.addActionListener(e -> {
            append(model.toEnd());
            refresh();
        });
        for (JButton button : List.of(start, back, forward, end)) {
            buttons.add(button);
        }
        side.add(buttons, BorderLayout.SOUTH);
        add(side, BorderLayout.EAST);
        refresh();
    }

    ReplayModel model() {
        return model;
    }

    String statusText() {
        return status.getText();
    }

    /** Шаг вперёд (для тестов и клавиатуры). */
    void stepForward() {
        forward.doClick();
    }

    private void append(List<GameEvent> events) {
        for (GameEvent event : events) {
            log.append(Text.describe(event) + System.lineSeparator());
        }
    }

    /** После шага назад журнал проще перестроить заново, чем вырезать строки. */
    private void trimLog() {
        int shown = model.position();
        model.toStart();
        log.setText("");
        for (int i = 0; i < shown; i++) {
            append(model.forward());
        }
    }

    private void refresh() {
        board.setPosition(model.game().board());
        board.setLastMove(model.lastMove());
        board.setCheckedKing(model.game().isCheck() ? model.game().board().kingSquare(model.game().sideToMove()) : null);
        String text = "Ход " + model.position() + " из " + model.length();
        if (model.atEnd()) {
            text += model.matchesSaved()
                    ? ". Позиция совпадает с сохранённой."
                    : ". ВНИМАНИЕ: позиция не совпадает с сохранённой!";
        }
        status.setText(text);
        start.setEnabled(!model.atStart());
        back.setEnabled(!model.atStart());
        forward.setEnabled(!model.atEnd());
        end.setEnabled(!model.atEnd());
    }

    /**
     * Открывает окно повтора.
     *
     * @param owner окно-родитель
     * @param file  файл партии
     * @throws IOException если файл не читается
     */
    static void showDialog(Window owner, Path file) throws IOException {
        ReplayPanel panel = new ReplayPanel(ReplayModel.open(file));
        JDialog dialog = new JDialog(owner, "Повтор партии: " + file.getFileName());
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
