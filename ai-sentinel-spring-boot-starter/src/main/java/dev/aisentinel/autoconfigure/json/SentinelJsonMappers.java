package dev.aisentinel.autoconfigure.json;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.aisentinel.core.contract.ContractRiskFactor;
import dev.aisentinel.core.contract.ContractSecurityAdvice;
import dev.aisentinel.core.contract.EvaluationRequest;
import dev.aisentinel.core.contract.EvaluationResponse;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Default Jackson 3 mappers for AI-Sentinel internal JSON contracts.
 * Host application {@link JsonMapper} instances are never mutated.
 */
public final class SentinelJsonMappers {

    private static final JsonMapper DEFAULT = JsonMapper.builder().build();

    private static final JsonMapper NON_NULL = JsonMapper.builder()
        .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
        .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        .build();

    private SentinelJsonMappers() {
    }

    public static JsonMapper defaults() {
        return DEFAULT;
    }

    public static JsonMapper nonNull() {
        return NON_NULL;
    }

    /**
     * Isolated evaluation-contract mapper. Unknown additive properties remain accepted and
     * omitted primitive booleans keep the 0.5.0 wire defaults.
     */
    public static JsonMapper evaluationContractMapper() {
        return JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .addMixIn(EvaluationRequest.class, EvaluationWireDefaults.class)
            .addMixIn(EvaluationResponse.class, EvaluationWireDefaults.class)
            .addMixIn(ContractRiskFactor.class, EvaluationWireDefaults.class)
            .addMixIn(ContractSecurityAdvice.class, EvaluationWireDefaults.class)
            .build();
    }

    public static JsonMapper evaluationContractMapper(JsonMapper source) {
        JsonMapper base = source != null ? source : defaults();
        return base.rebuild()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .addMixIn(EvaluationRequest.class, EvaluationWireDefaults.class)
            .addMixIn(EvaluationResponse.class, EvaluationWireDefaults.class)
            .addMixIn(ContractRiskFactor.class, EvaluationWireDefaults.class)
            .addMixIn(ContractSecurityAdvice.class, EvaluationWireDefaults.class)
            .build();
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    interface EvaluationWireDefaults {
        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean sessionPresent();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean sessionNew();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean startupGraceActive();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean proceed();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean humanReviewRecommended();
    }
}
