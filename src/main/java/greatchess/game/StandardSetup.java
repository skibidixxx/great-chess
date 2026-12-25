package greatchess.game;

import greatchess.model.Board;

import java.util.List;

/**
 * Начальная расстановка великих шахмат (по историческому варианту XVIII века).
 * Она центрально-симметрична: белый король на f1, чёрный на e10.
 */
public final class StandardSetup {

    /** Строки доски от 10-й горизонтали к 1-й; заглавные буквы — белые. */
    public static final List<String> ROWS = List.of(
            "rnbgkjvbnr",
            "ppppmmpppp",
            "....pp....",
            "..........",
            "..........",
            "..........",
            "..........",
            "....PP....",
            "PPPPMMPPPP",
            "RNBVJKGBNR");

    private StandardSetup() {
    }

    /**
     * Новая доска с начальной расстановкой.
     *
     * @return доска
     */
    public static Board board() {
        return Board.fromRows(ROWS);
    }
}
