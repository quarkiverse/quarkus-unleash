package io.quarkiverse.unleash.runtime;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import io.quarkiverse.unleash.UnleashJsonMapper;
import io.quarkus.arc.DefaultBean;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Singleton
@DefaultBean
public class DefaultUnleashJsonMapper implements UnleashJsonMapper {

    @Inject
    ObjectMapper objectMapper;

    @Override
    public <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JacksonException e) {
            throw new IllegalArgumentException(
                    "The given string value: " + json + " cannot be transformed to Json object: " + clazz,
                    e);
        }
    }
}
