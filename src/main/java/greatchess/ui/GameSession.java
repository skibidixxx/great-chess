package greatchess.ui;

import greatchess.bot.Bot;
import greatchess.bot.Evaluator;
import greatchess.bot.ParallelSearch;
import greatchess.bot.PlayerType;
import greatchess.bot.RandomBot;
import greatchess.bot.SearchBot;
import greatchess.bot.SearchResult;
import greatchess.bot.Searcher;
import greatchess.bot.SeededRandom;
import greatchess.bot.SequentialSearch;
import greatchess.game.Game;
import greatchess.game.GameEvent;
import greatchess.game.Move;
import greatchess.model.Color;
import greatchess.model.Square;
import greatchess.model.piece.Piece;
import greatchess.storage.GameStorage;
import greatchess.storage.SavedGame;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Состояние одной партии в окне: выбранная фигура, чей ход, ходы ботов. Это посредник между
 * моделью ({@link Game}) и представлением ({@link GameView}); сам он ничего не рисует, поэтому
 * его можно проверять тестами без экрана.
 *
 * <p>Боты думают в фоновом потоке {@code worker}, а результат применяется в потоке интерфейса
 * через {@code uiThread}. В тестах оба могут выполнять задачу сразу.
 */
final class GameSession {

    private final GameView view;
    private final Executor worker;
    private final Consumer<Runnable> uiThread;

    private Game game = new Game();
    private GameSettings settings = GameSettings.defaults();
    private SeededRandom random = new SeededRandom(settings.seed());
    private Searcher searcher = new SequentialSearch();

    private Square selected;
    private Set<Square> targets = Set.of();
    private Move lastMove;
    private Move hint;
    private boolean thinking;
    private boolean paused;
    /** Растёт при каждой новой партии: результат бота для старой партии отбрасывается. */
    private int generation;
    private int botDelayMillis;

    /**
     * Создаёт сессию.
     *
     * @param view     представление
     * @param worker   где думают боты
     * @param uiThread как вернуться в поток интерфейса
     */
    GameSession(GameView view, Executor worker, Consumer<Runnable> uiThread) {
        this.view = view;
        this.worker = worker;
        this.uiThread = uiThread;
    }

    /** Пауза между ходами ботов в партии без человека, чтобы за ней можно было следить. */
    void setBotDelayMillis(int millis) {
        botDelayMillis = millis;
    }

    // ---- состояние для представления ----------------------------------------------------

    Game game() {
        return game;
    }

    GameSettings settings() {
        return settings;
    }

    Square selected() {
        return selected;
    }

    Set<Square> targets() {
        return targets;
    }

    Move lastMove() {
        return lastMove;
    }

    Move hint() {
        return hint;
    }

    boolean isThinking() {
        return thinking;
    }

    boolean isPaused() {
        return paused;
    }

    /** Клетка короля под шахом или {@code null}. */
    Square checkedKing() {
        return game.isCheck() ? game.board().kingSquare(game.sideToMove()) : null;
    }

    PlayerType playerToMove() {
        return game.sideToMove() == Color.WHITE ? settings.white() : settings.black();
    }

    boolean humanToMove() {
        return playerToMove() == PlayerType.HUMAN && !game.status().isOver();
    }

    /** Оценка позиции с точки зрения белых, в сотых долях пешки. */
    int evaluation() {
        return Evaluator.evaluate(game.board(), Color.WHITE);
    }

    /** Текст строки состояния: чей ход, шах, результат. */
    String statusText() {
        if (game.status().isOver()) {
            return Text.describe(game.status());
        }
        String text = Text.sideToMove(game.sideToMove()) + " (" + Text.name(playerToMove()) + ")";
        if (game.isCheck()) {
            text += ". Шах!";
        }
        return text;
    }

    // ---- управление партией -------------------------------------------------------------

    /**
     * Начинает новую партию с заданными настройками.
     *
     * @param newSettings настройки
     */
    void newGame(GameSettings newSettings) {
        start(new Game(), newSettings, new SeededRandom(newSettings.seed()));
        view.positionChanged();
        view.showMessage("Новая партия. Белые: " + Text.name(settings.white())
                + ", чёрные: " + Text.name(settings.black()) + ".");
        continueGame();
    }

    private void start(Game newGame, GameSettings newSettings, SeededRandom newRandom) {
        generation++;
        thinking = false;
        paused = false;
        game = newGame;
        settings = newSettings;
        random = newRandom;
        searcher = createSearcher(newSettings);
        clearSelection();
        lastMove = null;
        view.thinkingChanged(false);
    }

    private Searcher createSearcher(GameSettings newSettings) {
        if (searcher instanceof AutoCloseable closeable) {
            closeQuietly(closeable);
        }
        if (newSettings.threads() > 1) {
            return new ParallelSearch(newSettings.threads());
        }
        return new SequentialSearch();
    }

    private static void closeQuietly(AutoCloseable closeable) {
        try {
            closeable.close();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Освобождает потоки перебора при закрытии окна. */
    void close() {
        generation++;
        if (searcher instanceof AutoCloseable closeable) {
            closeQuietly(closeable);
        }
    }

    /** Остановить партию ботов после текущего хода. */
    void pause() {
        paused = true;
        view.showMessage("Пауза.");
    }

    /** Продолжить партию ботов. */
    void resume() {
        paused = false;
        continueGame();
    }

    /**
     * Щелчок по клетке: выбрать свою фигуру или сделать ход выбранной фигурой.
     *
     * @param square клетка
     */
    void clickSquare(Square square) {
        if (thinking) {
            view.showMessage("Бот думает, подождите.");
            return;
        }
        if (!humanToMove()) {
            return;
        }
        if (selected != null && targets.contains(square)) {
            Move move = new Move(selected, square);
            clearSelection();
            apply(move);
            continueGame();
            return;
        }
        Piece piece = game.pieceAt(square);
        if (piece != null && piece.color() == game.sideToMove()) {
            select(square);
        } else if (selected != null) {
            view.showMessage(Text.capitalized(game.pieceAt(selected).type()) + " " + selected
                    + " так не ходит. Допустимые ходы отмечены точками.");
        } else if (piece != null) {
            view.showMessage("Сейчас " + Text.sideToMove(game.sideToMove()).toLowerCase() + ".");
        }
        view.positionChanged();
    }

    private void select(Square square) {
        selected = square;
        hint = null;
        targets = game.legalMoves().stream()
                .filter(move -> move.from().equals(square))
                .map(Move::to)
                .collect(Collectors.toSet());
        if (targets.isEmpty()) {
            view.showMessage("У этой фигуры нет допустимых ходов.");
        }
    }

    private void clearSelection() {
        selected = null;
        targets = Set.of();
        hint = null;
    }

    private void apply(Move move) {
        List<GameEvent> events = game.makeMove(move);
        lastMove = move;
        view.eventsHappened(events);
        view.positionChanged();
    }

    /** Если ход за ботом - запустить его в фоне. */
    void continueGame() {
        if (thinking || paused || game.status().isOver() || playerToMove() == PlayerType.HUMAN) {
            return;
        }
        Bot bot = bot(playerToMove());
        Game current = game;
        int expected = generation;
        boolean slowDown = !settings.hasHuman() && botDelayMillis > 0;
        setThinking(true);
        worker.execute(() -> {
            long started = System.currentTimeMillis();
            Move move = bot.chooseMove(current);
            if (slowDown) {
                sleepRemaining(started + botDelayMillis);
            }
            uiThread.accept(() -> {
                if (expected != generation) {
                    return;
                }
                setThinking(false);
                apply(move);
                continueGame();
            });
        });
    }

    private void setThinking(boolean value) {
        thinking = value;
        view.thinkingChanged(value);
    }

    private static void sleepRemaining(long until) {
        long rest = until - System.currentTimeMillis();
        if (rest > 0) {
            try {
                Thread.sleep(rest);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private Bot bot(PlayerType type) {
        if (type == PlayerType.BOT) {
            return new SearchBot(searcher, settings.depth(), random);
        }
        return new RandomBot(random);
    }

    /** Отменить последний ход; против бота - и его ответ, чтобы снова ходил человек. */
    void undo() {
        if (thinking) {
            view.showMessage("Бот думает, подождите.");
            return;
        }
        if (!game.canUndo()) {
            view.showMessage("Отменять нечего.");
            return;
        }
        clearSelection();
        do {
            view.eventsHappened(game.undo());
        } while (game.canUndo() && settings.hasHuman() && playerToMove() != PlayerType.HUMAN);
        List<Move> moves = game.moves();
        lastMove = moves.isEmpty() ? null : moves.get(moves.size() - 1);
        paused = !settings.hasHuman();
        view.positionChanged();
        continueGame();
    }

    /** Спросить у перебора лучший ход за сторону, которая сейчас ходит. */
    void requestHint() {
        if (thinking || game.status().isOver()) {
            return;
        }
        Game current = game;
        int expected = generation;
        setThinking(true);
        worker.execute(() -> {
            SearchResult result = searcher.search(current.board(), current.sideToMove(), settings.depth());
            uiThread.accept(() -> {
                if (expected != generation) {
                    return;
                }
                setThinking(false);
                hint = result.best();
                view.showMessage("Подсказка: " + Text.name(current.pieceAt(hint.from()).type()) + " "
                        + hint + " (оценка " + result.score() + ", просмотрено позиций: " + result.nodes() + ")");
                view.positionChanged();
            });
        });
    }

    // ---- файлы --------------------------------------------------------------------------

    /**
     * Сохраняет партию вместе с настройками и состоянием генератора случайных чисел.
     *
     * @param file файл
     * @throws IOException если записать не удалось
     */
    void save(Path file) throws IOException {
        if (thinking) {
            throw new IllegalStateException("бот думает, подождите");
        }
        GameStorage.save(new SavedGame(game, settings.white(), settings.black(), settings.depth(),
                settings.seed(), random.state()), file);
        view.showMessage("Партия сохранена в " + file.getFileName() + ".");
    }

    /**
     * Загружает партию и продолжает её с того же места.
     *
     * @param file файл
     * @throws IOException если файл не читается или испорчен
     */
    void load(Path file) throws IOException {
        SavedGame saved = GameStorage.load(file);
        GameSettings loaded = new GameSettings(saved.white(), saved.black(), saved.depth(),
                settings.threads(), saved.seed());
        start(saved.game(), loaded, new SeededRandom(saved.randomState()));
        List<Move> moves = game.moves();
        lastMove = moves.isEmpty() ? null : moves.get(moves.size() - 1);
        view.positionChanged();
        view.showMessage("Партия загружена из " + file.getFileName() + ": ходов " + moves.size() + ".");
        continueGame();
    }
}
