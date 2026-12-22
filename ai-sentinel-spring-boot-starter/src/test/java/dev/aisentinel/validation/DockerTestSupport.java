package dev.aisentinel.validation;

import org.junit.jupiter.api.Assumptions;
import org.testcontainers.DockerClientFactory;

/**
 * Docker-backed suites may skip on a developer machine without Docker.
 * CI sets {@code AISENTINEL_REQUIRE_DOCKER_TESTS=true} so a missing daemon fails
 * instead of producing a successful-looking zero-execution result.
 */
final class DockerTestSupport {

    private DockerTestSupport() {
    }

    static boolean dockerRequired() {
        return Boolean.parseBoolean(System.getenv().getOrDefault("AISENTINEL_REQUIRE_DOCKER_TESTS", "false"))
            || Boolean.parseBoolean(System.getProperty("aisentinel.require.docker.tests", "false"));
    }

    static void assumeDockerAvailable(String reason) {
        boolean available;
        try {
            available = DockerClientFactory.instance().isDockerAvailable();
        } catch (RuntimeException ex) {
            available = false;
            reason = reason + ": " + ex.getMessage();
        }
        if (available) {
            return;
        }
        if (dockerRequired()) {
            throw new AssertionError("Docker is required for this suite but is unavailable. " + reason);
        }
        Assumptions.assumeTrue(false, "Docker unavailable: " + reason);
    }

    static void failOrSkip(String reason, Exception cause) {
        if (dockerRequired()) {
            throw new AssertionError("Docker Redis is required for this suite but could not start. " + reason, cause);
        }
        Assumptions.assumeTrue(false, reason + ": " + cause);
    }
}
