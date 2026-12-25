package greatchess;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Правила отделены от интерфейса: Swing и вывод на консоль есть только в пакете ui. */
class ArchitectureTest {

    private static final Path SOURCES = Path.of("src/main/java/greatchess");

    @Test
    void onlyUiPackagePrints() throws IOException {
        assertEquals(List.of(), offenders(code ->
                code.contains("System.out") || code.contains("System.err") || code.contains("printStackTrace")));
    }

    @Test
    void onlyUiPackageUsesSwingOrAwt() throws IOException {
        assertEquals(List.of(), offenders(code ->
                code.contains("import javax.swing") || code.contains("import java.awt")));
    }

    private static List<Path> offenders(Predicate<String> bad) throws IOException {
        try (Stream<Path> files = Files.walk(SOURCES)) {
            return files
                    .filter(file -> file.toString().endsWith(".java"))
                    .filter(file -> !file.startsWith(SOURCES.resolve("ui")))
                    .filter(file -> bad.test(read(file)))
                    .toList();
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
