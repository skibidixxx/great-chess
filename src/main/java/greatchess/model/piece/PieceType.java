package greatchess.model.piece;

import greatchess.model.Color;

import java.util.function.Function;

/** Вид фигуры: буква для записи позиции и способ создать фигуру. */
public enum PieceType {
    /** Король. */
    KING('K', King::new),
    /** Генерал: ходит как ферзь. */
    GENERAL('G', General::new),
    /** Жираф: ферзь + конь. */
    GIRAFFE('J', Giraffe::new),
    /** Визирь: слон + конь. */
    VIZIER('V', Vizier::new),
    /** Боевая машина: ладья + конь. */
    WAR_MACHINE('M', WarMachine::new),
    /** Конь. */
    KNIGHT('N', Knight::new),
    /** Слон. */
    BISHOP('B', Bishop::new),
    /** Ладья. */
    ROOK('R', Rook::new),
    /** Пешка. */
    PAWN('P', Pawn::new);

    private final char symbol;
    private final Function<Color, Piece> factory;

    PieceType(char symbol, Function<Color, Piece> factory) {
        this.symbol = symbol;
        this.factory = factory;
    }

    /**
     * Буква фигуры (заглавная). В записи позиции белые — заглавные, чёрные — строчные.
     *
     * @return буква
     */
    public char symbol() {
        return symbol;
    }

    /**
     * Создаёт фигуру этого вида.
     *
     * @param color цвет
     * @return новая фигура
     */
    public Piece create(Color color) {
        return factory.apply(color);
    }

    /**
     * Вид фигуры по букве, регистр не важен.
     *
     * @param symbol буква
     * @return вид фигуры
     * @throws IllegalArgumentException если такой буквы нет
     */
    public static PieceType bySymbol(char symbol) {
        for (PieceType type : values()) {
            if (type.symbol == Character.toUpperCase(symbol)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестная фигура: " + symbol);
    }
}
