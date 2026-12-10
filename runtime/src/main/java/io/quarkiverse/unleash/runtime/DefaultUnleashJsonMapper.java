package io.quarkiverse.unleash.runtime;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import io.quarkiverse.unleash.UnleashJsonMapper;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;

@Singleton
@Reserve
@Priority(0)
public class DefaultUnleashJsonMapper implements UnleashJsonMapper {

    private final ObjectMapper objectMapper;

    @Inject
    public DefaultUnleashJsonMapper(ObjectMapper defaultObjectMapper) {
        this.objectMapper = defaultObjectMapper;
    }

    @Override
    public <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readerFor(clazz)
                    .without(
                            DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                            DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readValue(json);
        } catch (JacksonException e) {
            throw new IllegalArgumentException(
                    "The given string value: " + json + " cannot be transformed to Json object: " + clazz,
                    e);
        }
    }
}
