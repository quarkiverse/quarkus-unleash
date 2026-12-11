package io.quarkiverse.unleash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;
import tools.jackson.databind.ObjectMapper;

public class UnleashJsonMapperSubclassTest {

    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest().withApplicationRoot((jar) -> jar
            .addAsResource(new StringAsset(
                    "quarkus.unleash.active=false\n"
                            + "quarkus.unleash.url=http://localhost:4242/api\n"
                            + "quarkus.unleash.devservices.enabled=false\n"),
                    "application.properties")
            .addClasses(CustomObjectMapperProducer.class, FeatureVariantConsumer.class, Payload.class));

    @Inject
    MapperProbe mapperProbe;

    @Inject
    FeatureVariantConsumer consumer;

    @Test
    void appliesCompatibilitySettingsWithCustomObjectMapperSubclass() {
        assertEquals(0, mapperProbe.fromJson("{\"count\":null}").count);
        assertEquals(1, mapperProbe.fromJson("{\"count\":1} {\"count\":2}").count);
    }

    @Test
    void injectsFeatureVariantWithoutPayloadWithCustomObjectMapperSubclass() {
        assertNull(consumer.getPayload());
    }

    @Dependent
    public static class CustomObjectMapperProducer {

        @Produces
        @Singleton
        public ObjectMapper mapper() {
            return new CustomObjectMapper();
        }
    }

    public static class CustomObjectMapper extends ObjectMapper {
    }

    @ApplicationScoped
    public static class MapperProbe {

        @Inject
        UnleashJsonMapper mapper;

        public Payload fromJson(String json) {
            return mapper.fromJson(json, Payload.class);
        }
    }

    @ApplicationScoped
    public static class FeatureVariantConsumer {

        @FeatureVariant(name = "toggle")
        Instance<Payload> payload;

        public Payload getPayload() {
            return payload.get();
        }
    }

    public static class Payload {
        public int count;
    }
}
