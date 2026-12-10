package io.quarkiverse.unleash;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.getunleash.event.UnleashSubscriber;
import io.getunleash.metric.ClientRegistration;
import io.getunleash.repository.ToggleBootstrapProvider;
import io.quarkus.arc.Unremovable;
import io.quarkus.test.QuarkusExtensionTest;
import io.vertx.core.Vertx;

public class ToggleBootstrapProviderTest {

    private static final String BACKUP_FILE = "target/unleash-toggle-bootstrap-" + UUID.randomUUID() + ".json";

    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest().withApplicationRoot((jar) -> jar
            .addAsResource(new StringAsset(
                    "quarkus.unleash.url=http://localhost:4242/api\n"
                            + "quarkus.unleash.devservices.enabled=false\n"
                            + "quarkus.unleash.disable-polling=true\n"
                            + "quarkus.unleash.disable-metrics=true\n"
                            + "quarkus.unleash.backup-file=" + BACKUP_FILE),
                    "application.properties")
            .addClasses(VertxBootstrapProvider.class, DependentUnleashSubscriber.class));

    @Inject
    VertxBootstrapProvider bootstrapProvider;

    @Test
    void startsWithBootstrapProviderInjectingVertx() {
        assertNotNull(bootstrapProvider.vertx);
        assertTrue(bootstrapProvider.readCalled);
        assertTrue(DependentUnleashSubscriber.created);
        assertFalse(DependentUnleashSubscriber.destroyed);
    }

    @Singleton
    @Unremovable
    static class VertxBootstrapProvider implements ToggleBootstrapProvider {

        @Inject
        Vertx vertx;

        private boolean readCalled;

        @Override
        public Optional<String> read() {
            readCalled = true;
            return Optional.of("{\"version\":2,\"features\":[]}");
        }
    }

    @Dependent
    @Unremovable
    static class DependentUnleashSubscriber implements UnleashSubscriber {

        private static boolean created;
        private static boolean destroyed;

        @PostConstruct
        void onCreate() {
            created = true;
        }

        @PreDestroy
        void onDestroy() {
            destroyed = true;
        }

        @Override
        public void clientRegistered(ClientRegistration clientRegistration) {
        }
    }
}
