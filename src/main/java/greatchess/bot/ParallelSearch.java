package greatchess.bot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Параллельный перебор в пуле потоков: каждый ход в корне (кроме первого) — отдельная задача.
 * После использования пул нужно закрыть ({@link #close()}).
 */
public final class ParallelSearch extends RootSearch implements AutoCloseable {

    private final ExecutorService pool;

    /**
     * Создаёт перебор с пулом потоков.
     *
     * @param threads число потоков, не меньше 1
     */
    public ParallelSearch(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("Нужен хотя бы один поток: " + threads);
        }
        this.pool = Executors.newFixedThreadPool(threads);
    }

    @Override
    protected <T> List<T> runAll(List<Callable<T>> tasks) {
        try {
            List<T> results = new ArrayList<>(tasks.size());
            // invokeAll возвращает результаты в порядке задач, а не в порядке завершения
            for (Future<T> future : pool.invokeAll(tasks)) {
                results.add(future.get());
            }
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Перебор прерван", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка в потоке перебора", e.getCause());
        }
    }

    @Override
    public void close() {
        pool.shutdown();
    }
}
