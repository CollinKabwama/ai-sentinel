package dev.aisentinel.benchmark.deployment;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

final class DeploymentBenchmarkResultWriter {

    private static final JsonMapper JSON = dev.aisentinel.benchmark.BenchmarkJsonMapper.prettyNonNullMapper();

    private DeploymentBenchmarkResultWriter() {
    }

    static Path write(Path outputDir, String mode, List<DeploymentBenchmarkResult> results,
                      Map<String, Object> summary) throws IOException {
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve("deployment-" + mode + ".json");
        JSON.writeValue(out.toFile(), Map.of(
            "resultSchemaVersion", DeploymentBenchmarkVersions.SCHEMA_VERSION,
            "harnessVersion", DeploymentBenchmarkVersions.HARNESS_VERSION,
            "suiteName", DeploymentBenchmarkVersions.SUITE_NAME,
            "results", results,
            "summary", summary));
        return out;
    }
}
