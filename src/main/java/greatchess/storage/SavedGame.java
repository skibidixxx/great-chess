package greatchess.storage;

import greatchess.bot.PlayerType;
import greatchess.game.Game;

/**
 * Всё, что нужно, чтобы продолжить партию точно так же, как если бы она не прерывалась.
 *
 * @param game        партия с журналом ходов
 * @param white       кто играет белыми
 * @param black       кто играет чёрными
 * @param seed        посев, с которым партия начиналась
 * @param randomState состояние генератора случайных чисел на момент сохранения
 */
public record SavedGame(
        Game game,
        PlayerType white,
        PlayerType black,
        long seed,
        long randomState) {
}
