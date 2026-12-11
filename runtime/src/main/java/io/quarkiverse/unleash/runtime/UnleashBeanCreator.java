package io.quarkiverse.unleash.runtime;

import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.util.TypeLiteral;

import io.getunleash.Unleash;
import io.getunleash.event.UnleashSubscriber;
import io.getunleash.repository.ToggleBootstrapProvider;
import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;

public class UnleashBeanCreator implements BeanCreator<Unleash> {

    @Override
    public Unleash create(SyntheticCreationalContext<Unleash> context) {
        UnleashRuntimeTimeConfig runtimeConfig = context.getInjectedReference(UnleashRuntimeTimeConfig.class);
        Instance<UnleashSubscriber> unleashSubscribers = context
                .getInjectedReference(new TypeLiteral<Instance<UnleashSubscriber>>() {
                });
        Instance<ToggleBootstrapProvider> toggleBootstrapProviders = context
                .getInjectedReference(new TypeLiteral<Instance<ToggleBootstrapProvider>>() {
                });
        String defaultAppName = (String) context.getParams().get("defaultAppName");

        return UnleashCreator.createUnleashClient(runtimeConfig, defaultAppName, unleashSubscribers,
                toggleBootstrapProviders);
    }
}
