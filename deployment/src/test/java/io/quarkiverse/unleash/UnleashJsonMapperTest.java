package io.quarkiverse.unleash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.inject.Inject;

import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public class UnleashJsonMapperTest {

    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest().withApplicationRoot((jar) -> jar
            .addAsResource(new StringAsset(
                    "quarkus.unleash.active=false\n"
                            + "quarkus.unleash.url=http://localhost:4242/api\n"
                            + "quarkus.unleash.devservices.enabled=false\n"),
                    "application.properties"));

    @Inject
    UnleashJsonMapper mapper;

    @Inject
    ObjectMapper quarkusObjectMapper;

    @Test
    void preservesNullForPrimitiveBehaviorWithoutChangingQuarkusMapper() {
        String json = "{\"count\":null}";

        assertThrows(JacksonException.class, () -> quarkusObjectMapper.readValue(json, PrimitivePayload.class));
        assertEquals(0, mapper.fromJson(json, PrimitivePayload.class).count);
    }

    @Test
    void preservesTrailingTokenBehaviorWithoutChangingQuarkusMapper() {
        String json = "{\"count\":1} {\"count\":2}";

        assertThrows(JacksonException.class, () -> quarkusObjectMapper.readValue(json, PrimitivePayload.class));
        assertEquals(1, mapper.fromJson(json, PrimitivePayload.class).count);
    }

    public static class PrimitivePayload {
        public int count;
    }
}
