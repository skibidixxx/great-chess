package greatchess.ui;

import greatchess.bot.PlayerType;

/**
 * Настройки партии: кто играет за какой цвет и параметры ботов.
 *
 * @param white   кто играет белыми
 * @param black   кто играет чёрными
 * @param seed    посев генератора случайных чисел: один посев - одна и та же партия ботов
 */
record GameSettings(
        PlayerType white,
        PlayerType black,
        long seed) {

    static final long DEFAULT_SEED = 42;

    GameSettings {
    }

    /** Человек белыми против бота. */
    static GameSettings defaults() {
        return new GameSettings(PlayerType.HUMAN, PlayerType.RANDOM, DEFAULT_SEED);
    }

    boolean hasHuman() {
        return white == PlayerType.HUMAN || black == PlayerType.HUMAN;
    }
}
