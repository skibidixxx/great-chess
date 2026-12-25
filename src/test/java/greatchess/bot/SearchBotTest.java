package greatchess.bot;

import greatchess.game.DrawRules;
import greatchess.game.Game;
import greatchess.game.GameStatus;
import greatchess.game.Move;
import greatchess.game.MoveCommand;
import greatchess.game.MoveGenerator;
import greatchess.model.Board;
import greatchess.model.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static greatchess.Positions.board;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchBotTest {

    private final Searcher search = new SequentialSearch();

    private Move botMove(Game game, int depth) {
        return new SearchBot(search, depth, new SeededRandom(1)).chooseMove(game);
    }

    @Test
    void findsMateInOne() {
        Game game = new Game(board("Kc9 ka10 Mh8 Pa2 pj9"), Color.WHITE);
        game.makeMove(botMove(game, 2));
        assertEquals(GameStatus.WHITE_WINS, game.status());
    }

    @ParameterizedTest
    @CsvSource({"Ka1 kj10 Rd1 gd8 Pj2, d1-d8", "Ka1 kj10 Nc3 jd5 Pj2, c3-d5"})
    void takesUndefendedPiece(String position, String capture) {
        Game game = new Game(board(position), Color.WHITE);
        assertEquals(Move.parse(capture), botMove(game, 2));
    }

    /** Пешку e8 защищает пешка f9: на глубине 1 бот жадничает, на глубине 2 уже нет. */
    @Test
    void doesNotTradeRookForDefendedPawn() {
        Board board = board("Ka1 kb10 Re5 pe8 pf9");
        Move greedy = Move.parse("e5-e8");

        assertTrue(search.search(board, Color.WHITE, 1).bestMoves().contains(greedy));
        assertFalse(search.search(board, Color.WHITE, 2).bestMoves().contains(greedy));
    }

    /** Отсечения не должны менять ответ: сравниваем с полным перебором без них. */
    @ParameterizedTest
    @ValueSource(strings = {
            "Ka1 kj10 Je4 ge7 Pb2 pb9 Nd3 nh8",
            "Kf1 ke10 Ve2 Md3 mg8 bc6 Pe4 pf6",
            "Kc3 ka1 Jh6 rb10"})
    void alphaBetaGivesSameResultAsFullSearch(String position) {
        Board board = board(position);
        for (int depth = 1; depth <= 3; depth++) {
            SearchResult result = search.search(board, Color.WHITE, depth);

            List<Move> best = new ArrayList<>();
            int bestScore = Integer.MIN_VALUE;
            for (Move move : MoveGenerator.legalMoves(board, Color.WHITE)) {
                MoveCommand command = new MoveCommand(board, move);
                command.execute();
                int score = -fullSearch(board, Color.BLACK, depth - 1, 1);
                command.undo();
                if (score > bestScore) {
                    bestScore = score;
                    best.clear();
                }
                if (score == bestScore) {
                    best.add(move);
                }
            }

            assertEquals(bestScore, result.score(), "глубина " + depth);
            assertEquals(Set.copyOf(best), Set.copyOf(result.bestMoves()), "глубина " + depth);
        }
    }

    private static int fullSearch(Board board, Color side, int depth, int ply) {
        if (DrawRules.isInsufficientMaterial(board)) {
            return 0;
        }
        List<Move> moves = MoveGenerator.legalMoves(board, side);
        if (moves.isEmpty()) {
            return board.isInCheck(side) ? ply - AlphaBeta.MATE : 0;
        }
        if (depth == 0) {
            return Evaluator.evaluate(board, side);
        }
        int best = Integer.MIN_VALUE;
        for (Move move : moves) {
            MoveCommand command = new MoveCommand(board, move);
            command.execute();
            best = Math.max(best, -fullSearch(board, side.opposite(), depth - 1, ply + 1));
            command.undo();
        }
        return best;
    }

    @Test
    void searchBotBeatsRandomBot() {
        Game game = new Game();
        SeededRandom random = new SeededRandom(3);
        Bot white = new SearchBot(search, 2, random);
        Bot black = new RandomBot(random);
        while (!game.status().isOver() && game.moves().size() < 400) {
            Bot bot = game.sideToMove() == Color.WHITE ? white : black;
            game.makeMove(bot.chooseMove(game));
        }
        assertEquals(GameStatus.WHITE_WINS, game.status());
        assertEquals(45, game.moves().size());
    }
}
