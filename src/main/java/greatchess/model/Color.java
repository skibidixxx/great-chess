package greatchess.model;

/** Цвет игрока. */
public enum Color {
    /** Белые: ходят первыми, их пешки идут вверх — к 10-й горизонтали. */
    WHITE(1),
    /** Чёрные: их пешки идут вниз — к 1-й горизонтали. */
    BLACK(-1);

    private final int forward;

    Color(int forward) {
        this.forward = forward;
    }

    /**
     * Направление движения пешки.
     *
     * @return +1 для белых, -1 для чёрных
     */
    public int forward() {
        return forward;
    }

    /**
     * Цвет соперника.
     *
     * @return противоположный цвет
     */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /**
     * Горизонталь, на которой пешка превращается в генерала.
     *
     * @return номер горизонтали от 0 до 9
     */
    public int lastRank() {
        return this == WHITE ? Square.SIZE - 1 : 0;
    }
}
