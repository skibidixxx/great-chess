package greatchess.ui;

import greatchess.bot.PlayerType;

/**
 * Настройки партии: кто играет за какой цвет и параметры ботов.
 *
 * @param white   кто играет белыми
 * @param black   кто играет чёрными
 * @param depth   глубина перебора бота в полуходах
 * @param seed    посев генератора случайных чисел: один посев - одна и та же партия ботов
 */
record GameSettings(
        PlayerType white,
        PlayerType black,
        int depth,
        long seed) {

    static final int DEFAULT_DEPTH = 4;
    static final long DEFAULT_SEED = 42;

    GameSettings {
        if (depth < 1) {
            throw new IllegalArgumentException("глубина должна быть не меньше 1");
        }
    }

    /** Человек белыми против бота. */
    static GameSettings defaults() {
        return new GameSettings(PlayerType.HUMAN, PlayerType.BOT, DEFAULT_DEPTH, DEFAULT_SEED);
    }

    boolean hasHuman() {
        return white == PlayerType.HUMAN || black == PlayerType.HUMAN;
    }
}
