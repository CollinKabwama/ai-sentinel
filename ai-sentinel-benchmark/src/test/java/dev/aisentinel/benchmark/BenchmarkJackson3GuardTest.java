package dev.aisentinel.benchmark;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class BenchmarkJackson3GuardTest {

    @Test
    void benchmarkProductionClassesDoNotReferenceJackson2Databind() throws IOException {
        Path classes = Path.of("target/classes");
        assertThat(classes).isDirectory();
        try (Stream<Path> files = Files.walk(classes)) {
            files.filter(path -> path.toString().endsWith(".class")).forEach(path -> {
                try {
                    String bytes = Files.readString(path, java.nio.charset.StandardCharsets.ISO_8859_1);
                    assertThat(bytes)
                        .as(path.toString())
                        .doesNotContain("com/fasterxml/jackson/databind");
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
    }
}
