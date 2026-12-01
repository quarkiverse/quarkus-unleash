package io.quarkiverse.unleash;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

public class UnleashSubscriberTest {

    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest()
            .withApplicationRoot((jar) -> jar.addClasses(ClientRegisteredUnleashSubscriber.class));

    @Inject
    ClientRegisteredUnleashSubscriber unleashSubscriber;

    @Test
    void test() {
        assertTrue(unleashSubscriber.isClientRegistered());
    }
}
