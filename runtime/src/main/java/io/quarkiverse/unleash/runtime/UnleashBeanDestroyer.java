package io.quarkiverse.unleash.runtime;

import io.getunleash.Unleash;
import io.quarkus.arc.BeanDestroyer;
import io.quarkus.arc.SyntheticCreationalContext;

public class UnleashBeanDestroyer implements BeanDestroyer<Unleash> {

    @Override
    public void destroy(Unleash unleash, SyntheticCreationalContext<Unleash> context) {
        UnleashCreator.shutdown(unleash);
    }
}
