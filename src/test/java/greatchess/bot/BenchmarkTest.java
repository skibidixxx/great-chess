package greatchess.bot;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkTest {

    @Test
    void measuresThreePositionsAndAnswersAgree() {
        List<Benchmark.Row> seen = new ArrayList<>();
        List<Benchmark.Row> rows = new Benchmark(2, 2, 42).run(seen::add);
        assertEquals(3, rows.size());
        assertEquals(rows, seen);
        for (Benchmark.Row row : rows) {
            assertTrue(row.sameAnswer(), row.position());
            assertTrue(row.singleNodes() > 0);
            assertTrue(row.parallelNodes() > 0);
            assertTrue(row.speedup() > 0);
        }
        assertEquals("начало", rows.get(0).position());
    }
}
