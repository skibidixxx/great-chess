package greatchess.ui;

import greatchess.bot.PlayerType;
import greatchess.game.GameEvent;
import greatchess.game.GameStatus;
import greatchess.model.Color;
import greatchess.model.piece.PieceType;

/** Русский текст для событий и названий. */
final class Text {

    private Text() {
    }

    /** Название фигуры с заглавной буквы, например для подсказок. */
    static String capitalized(PieceType type) {
        String name = name(type);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    static String sideToMove(Color color) {
        return color == Color.WHITE ? "Ход белых" : "Ход чёрных";
    }

    static String name(Color color) {
        return color == Color.WHITE ? "белые" : "чёрные";
    }

    static String name(PieceType type) {
        return switch (type) {
            case KING -> "король";
            case GENERAL -> "генерал";
            case GIRAFFE -> "жираф";
            case VIZIER -> "визирь";
            case KNIGHT -> "конь";
            case BISHOP -> "слон";
            case ROOK -> "ладья";
            case WAR_MACHINE -> "боевая машина";
            case PAWN -> "пешка";
        };
    }

    static String name(PlayerType player) {
        return switch (player) {
            case HUMAN -> "человек";
            case RANDOM -> "случайный бот";
            case BOT -> "бот с перебором";
        };
    }

    static String describe(GameEvent event) {
        if (event instanceof GameEvent.MoveMade made) {
            int number = (made.ply() + 1) / 2;
            String dots = made.color() == Color.WHITE ? ". " : "... ";
            return number + dots + name(made.color()) + ": " + name(made.piece()) + " " + made.move();
        }
        if (event instanceof GameEvent.PieceCaptured taken) {
            return "    взятие: " + name(taken.piece()) + " (" + name(taken.color()) + ") на " + taken.square();
        }
        if (event instanceof GameEvent.PawnPromoted promoted) {
            return "    пешка превращается в генерала на " + promoted.square();
        }
        if (event instanceof GameEvent.Check check) {
            return "    Шах! Под ударом " + (check.kingColor() == Color.WHITE ? "белый" : "чёрный") + " король.";
        }
        if (event instanceof GameEvent.GameEnded ended) {
            return describe(ended.result());
        }
        if (event instanceof GameEvent.MoveUndone undone) {
            return "Ход " + undone.move() + " отменён.";
        }
        throw new IllegalArgumentException("неизвестное событие " + event);
    }

    static String describe(GameStatus status) {
        return switch (status) {
            case IN_PROGRESS -> "Партия не окончена.";
            case WHITE_WINS -> "Мат! Победили белые.";
            case BLACK_WINS -> "Мат! Победили чёрные.";
            case STALEMATE -> "Ничья: пат.";
            case INSUFFICIENT_MATERIAL -> "Ничья: ни одна сторона не может поставить мат.";
        };
    }
}
