package greatchess.game;

import greatchess.model.Board;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;
import greatchess.model.piece.PieceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static greatchess.Positions.board;
import static greatchess.Positions.sq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void initialPositionHasTwentyTwoPiecesOnEachSide() {
        Game game = new Game();
        Board board = game.board();

        assertEquals(Color.WHITE, game.sideToMove());
        for (Color color : Color.values()) {
            Map<PieceType, Integer> count = new EnumMap<>(PieceType.class);
            board.squaresOf(color).forEach(s -> count.merge(board.get(s).type(), 1, Integer::sum));
            assertEquals(Map.of(PieceType.KING, 1, PieceType.GENERAL, 1, PieceType.GIRAFFE, 1,
                    PieceType.VIZIER, 1, PieceType.KNIGHT, 2, PieceType.BISHOP, 2, PieceType.ROOK, 2,
                    PieceType.WAR_MACHINE, 2, PieceType.PAWN, 10), count);
        }
    }

    @ParameterizedTest
    @CsvSource({"f1, K", "e10, k", "g1, G", "d10, g", "e1, J", "f10, j", "d1, V", "g10, v",
            "e2, M", "f9, m", "e3, P", "f8, p", "a1, R", "j10, r"})
    void initialSetupMatchesRules(String square, char symbol) {
        assertEquals(Piece.fromSymbol(symbol), new Game().pieceAt(sq(square)));
    }

    /** 10 ходов пешками, 4 конями, 1 визирем, 1 жирафом и 8 боевыми машинами. */
    @Test
    void initialPositionHasTwentyFourMoves() {
        assertEquals(24, new Game().legalMoves().size());
    }

    @Test
    void moveSwitchesSideAndReturnsEvent() {
        Game game = new Game();
        List<GameEvent> events = game.makeMove(Move.parse("e3-e4"));

        assertEquals(List.of(new GameEvent.MoveMade(1, Color.WHITE, PieceType.PAWN, Move.parse("e3-e4"))), events);
        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(List.of(Move.parse("e3-e4")), game.moves());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "e5-e6",   // пустая клетка
            "a9-a8",   // чужая фигура
            "a2-a4",   // двойного хода пешки нет
            "c1-c3",   // слон так не ходит
            "a1-a2",   // на свою фигуру
            "f1-f1"})  // никуда
    void illegalMoveThrowsAndChangesNothing(String move) {
        Game game = new Game();
        assertThrows(IllegalMoveException.class, () -> game.makeMove(Move.parse(move)));
        assertEquals(new Game().board(), game.board());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    void moveThatLeavesKingInCheckThrows() {
        Game game = new Game(board("Ka1 Ra5 ra10 kj10"), Color.WHITE);
        assertThrows(IllegalMoveException.class, () -> game.makeMove(Move.parse("a5-b5")));
    }

    @ParameterizedTest
    @CsvSource({
            "Kc9 ka10 Mh8, h8-a8",   // боевая машина
            "Kc2 ka1 Vb5,  b5-c3",   // визирь
            "Kc3 ka1 Jh6,  h6-c1"})  // жираф
    void checkmateEndsTheGame(String position, String mate) {
        Game game = new Game(board(position), Color.WHITE);

        List<GameEvent> events = game.makeMove(Move.parse(mate));

        assertEquals(GameStatus.WHITE_WINS, game.status());
        assertTrue(events.contains(new GameEvent.GameEnded(GameStatus.WHITE_WINS)));
        assertEquals(List.of(), game.legalMoves());
        assertThrows(IllegalMoveException.class, () -> game.makeMove(Move.parse("a10-b10")));
    }

    @Test
    void stalemateIsDraw() {
        Game game = new Game(board("Kj10 ka1 Gc9"), Color.WHITE);
        game.makeMove(Move.parse("c9-c2"));
        assertEquals(GameStatus.STALEMATE, game.status());
    }

    @Test
    void eventsDescribeCapturePromotionAndCheck() {
        Game game = new Game(board("Ka1 kg10 Pe9 rd10"), Color.WHITE);
        Move move = Move.parse("e9-d10");

        assertEquals(List.of(
                new GameEvent.MoveMade(1, Color.WHITE, PieceType.PAWN, move),
                new GameEvent.PieceCaptured(Color.BLACK, PieceType.ROOK, sq("d10")),
                new GameEvent.PawnPromoted(Color.WHITE, sq("d10")),
                new GameEvent.Check(Color.BLACK)), game.makeMove(move));
    }

    @Test
    void capturingLastStrongPieceEndsInDraw() {
        Game game = new Game(board("Ke1 ke10 Ne3 rd5"), Color.WHITE);
        game.makeMove(Move.parse("e3-d5"));
        assertEquals(GameStatus.INSUFFICIENT_MATERIAL, game.status());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ke1 Ra1",              // нет чёрного короля
            "Ke1 ke10 Ra10",        // чёрные под шахом, а ходят белые
            "Ke1 ke10 Pa10"})       // пешка на последней горизонтали
    void impossiblePositionIsRejected(String position) {
        assertThrows(IllegalArgumentException.class, () -> new Game(board(position), Color.WHITE));
    }

    @Test
    void returnedBoardIsACopy() {
        Game game = new Game();
        game.board().remove(Square.parse("e3"));
        assertEquals(Piece.fromSymbol('P'), game.pieceAt(sq("e3")));
    }
}
