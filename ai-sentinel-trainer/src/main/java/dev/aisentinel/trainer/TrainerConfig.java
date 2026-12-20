package dev.aisentinel.trainer;

import tools.jackson.databind.json.JsonMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Minimal trainer wiring, including the shared Jackson 3 {@link JsonMapper} bean. */
@Configuration
public class TrainerConfig {

    @Bean
    public JsonMapper trainerJsonMapper() {
        return TrainerJsonMapper.create();
    }
}
