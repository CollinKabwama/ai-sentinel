package dev.aisentinel.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class DemoIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    RestTestClient rest;

    @Test
    void helloReturnsOk() {
        rest.get().uri("http://localhost:" + port + "/api/hello")
            .exchange()
            .expectStatus().isOk()
            .expectBody(String.class)
            .value(body -> org.assertj.core.api.Assertions.assertThat(body)
                .contains("Hello from ai-sentinel demo"));
    }

    @Test
    void actuatorHealthAndScoringWork() {
        rest.get().uri("http://localhost:" + port + "/api/hello")
            .exchange()
            .expectStatus().is2xxSuccessful();

        rest.get().uri("http://localhost:" + port + "/actuator/health")
            .exchange()
            .expectStatus().is2xxSuccessful();
    }
}
