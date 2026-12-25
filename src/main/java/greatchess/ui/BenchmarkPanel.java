package greatchess.ui;

import greatchess.bot.Benchmark;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

/** Окно замера: однопоточный и параллельный перебор на одних и тех же позициях. */
final class BenchmarkPanel extends JPanel {

    private static final String[] COLUMNS = {
        "Позиция", "1 поток, мс", "Параллельно, мс", "Ускорение", "Узлов (1)", "Узлов (парал.)", "Тот же ответ"
    };

    private final JSpinner depth = new JSpinner(new SpinnerNumberModel(5, 1, 7, 1));
    private final JSpinner threads;
    private final JButton run = new JButton("Запустить");
    private final JLabel note = new JLabel("Нажмите «Запустить»; на глубине 5 замер занимает около минуты.");
    private final DefaultTableModel table = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    BenchmarkPanel(GameSettings settings) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        threads = new JSpinner(new SpinnerNumberModel(Math.max(2, settings.threads()), 2, 64, 1));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(new JLabel("Глубина:"));
        controls.add(depth);
        controls.add(new JLabel("Потоков:"));
        controls.add(threads);
        controls.add(run);
        add(controls, BorderLayout.NORTH);
        JTable view = new JTable(table);
        view.setPreferredScrollableViewportSize(new Dimension(760, 90));
        add(new JScrollPane(view), BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
        run.addActionListener(e -> start(settings.seed()));
    }

    /** Таблица результатов (для тестов). */
    DefaultTableModel tableModel() {
        return table;
    }

    /**
     * Добавляет строку результата в таблицу.
     *
     * @param row строка замера
     */
    void addRow(Benchmark.Row row) {
        table.addRow(new Object[] {
            row.position(),
            String.format("%.0f", row.singleMillis()),
            String.format("%.0f", row.parallelMillis()),
            String.format("%.2fx", row.speedup()),
            String.format("%,d", row.singleNodes()),
            String.format("%,d", row.parallelNodes()),
            row.sameAnswer() ? "да" : "нет",
        });
    }

    private void start(long seed) {
        table.setRowCount(0);
        run.setEnabled(false);
        note.setText("Идёт замер, лучшее время из " + Benchmark.REPEATS + " запусков...");
        Benchmark benchmark = new Benchmark((Integer) depth.getValue(), (Integer) threads.getValue(), seed);
        new SwingWorker<List<Benchmark.Row>, Benchmark.Row>() {
            @Override
            protected List<Benchmark.Row> doInBackground() {
                return benchmark.run(this::publish);
            }

            @Override
            protected void process(List<Benchmark.Row> rows) {
                rows.forEach(BenchmarkPanel.this::addRow);
            }

            @Override
            protected void done() {
                run.setEnabled(true);
                note.setText("Готово. Лучшие ходы и оценка должны совпадать; "
                        + "число узлов параллельного перебора может отличаться.");
            }
        }.execute();
    }

    /**
     * Открывает окно замера.
     *
     * @param owner    окно-родитель
     * @param settings текущие настройки (число потоков и посев)
     */
    static void showDialog(Window owner, GameSettings settings) {
        JDialog dialog = new JDialog(owner, "Замер скорости перебора");
        dialog.setContentPane(new BenchmarkPanel(settings));
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
