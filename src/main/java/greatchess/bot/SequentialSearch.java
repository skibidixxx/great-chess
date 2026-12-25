package greatchess.bot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** Однопоточный перебор: задачи выполняются по очереди. */
public final class SequentialSearch extends RootSearch {

    /** Создаёт перебор. */
    public SequentialSearch() {
    }

    @Override
    protected <T> List<T> runAll(List<Callable<T>> tasks) {
        List<T> results = new ArrayList<>(tasks.size());
        for (Callable<T> task : tasks) {
            try {
                results.add(task.call());
            } catch (Exception e) {
                throw new IllegalStateException("Ошибка перебора", e);
            }
        }
        return results;
    }
}
