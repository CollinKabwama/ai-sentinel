package dev.aisentinel.trainer;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class TrainerConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withUserConfiguration(TrainerConfig.class);

    @Test
    void exposesJsonMapperBean() {
        runner.run(ctx -> assertThat(ctx.getBean(JsonMapper.class)).isNotNull());
    }
}
