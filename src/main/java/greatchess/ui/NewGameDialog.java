package greatchess.ui;

import greatchess.bot.PlayerType;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.GridLayout;

/** Диалог «Новая партия»: кто играет и параметры ботов. */
final class NewGameDialog {

    private final JComboBox<PlayerType> white = players();
    private final JComboBox<PlayerType> black = players();
    private final JSpinner depth = new JSpinner(new SpinnerNumberModel(GameSettings.DEFAULT_DEPTH, 1, 8, 1));
    private final JSpinner threads = new JSpinner(new SpinnerNumberModel(1, 1, 64, 1));
    private final JSpinner seed = new JSpinner(new SpinnerNumberModel((int) GameSettings.DEFAULT_SEED, 0, 1_000_000, 1));

    NewGameDialog(GameSettings current) {
        white.setSelectedItem(current.white());
        black.setSelectedItem(current.black());
        depth.setValue(current.depth());
        threads.setValue(current.threads());
        seed.setValue((int) current.seed());
    }

    private static JComboBox<PlayerType> players() {
        JComboBox<PlayerType> box = new JComboBox<>(PlayerType.values());
        box.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(Text.name((PlayerType) value));
                return this;
            }
        });
        return box;
    }

    /** Форма с полями; вынесена отдельно, чтобы её можно было собрать без экрана. */
    JComponent form() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        panel.add(new JLabel("Белые:"));
        panel.add(white);
        panel.add(new JLabel("Чёрные:"));
        panel.add(black);
        panel.add(new JLabel("Глубина перебора:"));
        panel.add(depth);
        panel.add(new JLabel("Потоков перебора:"));
        panel.add(threads);
        panel.add(new JLabel("Посев случайных чисел:"));
        panel.add(seed);
        return panel;
    }

    /** Настройки, введённые в форму. */
    GameSettings settings() {
        return new GameSettings(
                (PlayerType) white.getSelectedItem(),
                (PlayerType) black.getSelectedItem(),
                (Integer) depth.getValue(),
                (Integer) threads.getValue(),
                ((Integer) seed.getValue()).longValue());
    }

    /**
     * Показывает диалог.
     *
     * @param parent окно-родитель
     * @return настройки или {@code null}, если нажали «Отмена»
     */
    GameSettings show(Component parent) {
        int answer = JOptionPane.showConfirmDialog(parent, form(), "Новая партия",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return answer == JOptionPane.OK_OPTION ? settings() : null;
    }
}
