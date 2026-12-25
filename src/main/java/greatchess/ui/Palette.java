package greatchess.ui;

import java.awt.Color;

/** Цвета интерфейса в одном месте. */
final class Palette {

    static final Color LIGHT_SQUARE = new Color(0xEE, 0xDC, 0xB6);
    static final Color DARK_SQUARE = new Color(0xB0, 0x82, 0x5E);
    static final Color FRAME = new Color(0x4A, 0x34, 0x25);
    static final Color COORDINATES = new Color(0xF4, 0xEA, 0xD5);
    static final Color SELECTED = new Color(0xFF, 0xD7, 0x00, 150);
    static final Color LAST_MOVE = new Color(0x3A, 0x8E, 0xE6, 90);
    static final Color TARGET = new Color(0x1E, 0x7D, 0x32, 150);
    static final Color CHECK = new Color(0xE5, 0x39, 0x35, 170);
    static final Color HINT = new Color(0x8E, 0x24, 0xAA, 120);

    private Palette() {
    }
}
