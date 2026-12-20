package dev.aisentinel.trainer;

import tools.jackson.databind.json.JsonMapper;

/**
 * Shared Jackson 3 mapper for trainer JSON. Java time modules are built into Jackson 3 databind.
 */
final class TrainerJsonMapper {

    private TrainerJsonMapper() {
    }

    static JsonMapper create() {
        return JsonMapper.builder().build();
    }
}
