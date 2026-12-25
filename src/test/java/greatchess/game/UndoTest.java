package greatchess.game;

import greatchess.bot.RandomBot;
import greatchess.bot.SeededRandom;
import greatchess.model.Board;
import greatchess.model.Color;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UndoTest {

    @Test
    void undoRestoresPositionSideAndJournal() {
        Game game = new Game();
        game.makeMove(Move.parse("e3-e4"));

        assertEquals(List.of(new GameEvent.MoveUndone(Move.parse("e3-e4"))), game.undo());

        assertEquals(new Game().board(), game.board());
        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(List.of(), game.moves());
    }

    @Test
    void undoAfterMateReopensTheGame() {
        Game game = new Game(board("Kc9 ka10 Mh8"), Color.WHITE);
        game.makeMove(Move.parse("h8-a8"));

        game.undo();

        assertEquals(GameStatus.IN_PROGRESS, game.status());
        assertEquals(board("Kc9 ka10 Mh8"), game.board());
    }

    @Test
    void undoWithoutMovesThrows() {
        Game game = new Game();
        assertFalse(game.canUndo());
        assertThrows(IllegalStateException.class, game::undo);
    }

    /** Длинная случайная партия (со взятиями и превращениями) отматывается назад позиция в позицию. */
    @Test
    void undoingWholeGameReplaysEveryPositionBackwards() {
        Game game = new Game();
        RandomBot bot = new RandomBot(new SeededRandom(6));
        List<Board> positions = new ArrayList<>();
        while (!game.status().isOver()) {
            positions.add(game.board());
            game.makeMove(bot.chooseMove(game));
        }

        for (int ply = positions.size() - 1; ply >= 0; ply--) {
            game.undo();
            assertEquals(positions.get(ply), game.board(), "позиция перед полуходом " + (ply + 1));
        }
        assertFalse(game.canUndo());
    }
}
