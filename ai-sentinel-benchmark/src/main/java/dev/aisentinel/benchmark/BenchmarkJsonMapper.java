package dev.aisentinel.benchmark;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Jackson 3 mappers for unpublished benchmark report reading and writing.
 */
public final class BenchmarkJsonMapper {

    private BenchmarkJsonMapper() {
    }

    public static JsonMapper mapper() {
        return JsonMapper.builder().build();
    }

    public static JsonMapper prettyNonNullMapper() {
        return JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
            .build();
    }
}
