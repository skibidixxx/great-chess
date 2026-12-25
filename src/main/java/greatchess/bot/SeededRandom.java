package greatchess.bot;

/**
 * Генератор псевдослучайных чисел (алгоритм SplitMix64). Вся случайность в программе идёт через него:
 * один и тот же посев даёт одну и ту же партию, а всё состояние — одно число, которое сохраняется в JSON.
 */
public final class SeededRandom {

    private long state;

    /**
     * Создаёт генератор.
     *
     * @param seed посев (или сохранённое состояние {@link #state()})
     */
    public SeededRandom(long seed) {
        this.state = seed;
    }

    /**
     * Следующее число.
     *
     * @return псевдослучайное число
     */
    public long nextLong() {
        state += 0x9E3779B97F4A7C15L;
        long z = state;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    /**
     * Число от 0 до {@code bound - 1}.
     *
     * @param bound верхняя граница, больше нуля
     * @return псевдослучайное число
     */
    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound должен быть положительным: " + bound);
        }
        return (int) Long.remainderUnsigned(nextLong(), bound);
    }

    /**
     * Текущее состояние: генератор, созданный с этим числом, продолжит ту же последовательность.
     *
     * @return состояние
     */
    public long state() {
        return state;
    }
}
