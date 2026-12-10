package io.quarkiverse.unleash.runtime;

import jakarta.enterprise.inject.Instance;

import org.jboss.logging.Logger;

import io.getunleash.DefaultUnleash;
import io.getunleash.Unleash;
import io.getunleash.event.UnleashSubscriber;
import io.getunleash.repository.ToggleBootstrapProvider;
import io.getunleash.util.UnleashConfig;
import io.getunleash.util.UnleashScheduledExecutorImpl;

public class UnleashCreator {

    private static final Logger LOGGER = Logger.getLogger(UnleashCreator.class);

    /**
     * Creates the Unleash client exposed as a CDI bean. Called at runtime by {@link UnleashBeanCreator}.
     */
    public static Unleash createUnleashClient(UnleashRuntimeTimeConfig unleashRuntimeTimeConfig, String defaultAppName,
            Instance<UnleashSubscriber> unleashSubscribers,
            Instance<ToggleBootstrapProvider> toggleBootstrapProviders) {
        if (!unleashRuntimeTimeConfig.active()) {
            LOGGER.info("Unleash extension disabled from configuration");
            return new NoOpUnleash();
        }
        String app = unleashRuntimeTimeConfig.appName().orElse(defaultAppName);
        Unleash unleash = createUnleash(unleashRuntimeTimeConfig, app, unleashSubscribers, toggleBootstrapProviders);
        LOGGER.infof("Unleash client application '%s' fetch feature toggle names: %s", app,
                unleash.more().getFeatureToggleNames());
        return unleash;
    }

    /**
     * Shuts down the Unleash client. Failures are logged and not rethrown so they don't block application shutdown.
     */
    public static void shutdown(Unleash unleash) {
        try {
            unleash.shutdown();
        } catch (Exception e) {
            LOGGER.error("The shutdown of the Unleash client failed", e);
        }
    }

    public static Unleash createUnleash(UnleashRuntimeTimeConfig unleashRuntimeTimeConfig, String name) {
        return createUnleash(unleashRuntimeTimeConfig, name, null, null);
    }

    private static Unleash createUnleash(UnleashRuntimeTimeConfig unleashRuntimeTimeConfig, String name,
            Instance<UnleashSubscriber> unleashSubscribers,
            Instance<ToggleBootstrapProvider> toggleBootstrapProviders) {
        UnleashConfig.Builder builder = UnleashConfig.builder()
                .unleashAPI(unleashRuntimeTimeConfig.url())
                .appName(name)
                /*
                 * This is needed to prevent UnleashConfig from using a static executor instance
                 * which doesn't work well in dev mode when Quarkus is live reloaded.
                 */
                .scheduledExecutor(new UnleashScheduledExecutorImpl());

        unleashRuntimeTimeConfig.instanceId().ifPresent(builder::instanceId);
        unleashRuntimeTimeConfig.token().ifPresent(s -> builder.customHttpHeader("Authorization", s));
        unleashRuntimeTimeConfig.environment().ifPresent(builder::environment);
        unleashRuntimeTimeConfig.projectName().ifPresent(builder::projectName);
        unleashRuntimeTimeConfig.backupFile().ifPresent(builder::backupFile);
        unleashRuntimeTimeConfig.namePrefix().ifPresent(builder::namePrefix);
        unleashRuntimeTimeConfig.customHeaders().forEach(header -> builder.customHttpHeader(header.name(), header.value()));

        builder.fetchTogglesInterval(unleashRuntimeTimeConfig.fetchTogglesInterval());
        builder.sendMetricsInterval(unleashRuntimeTimeConfig.sendMetricsInterval());
        builder.synchronousFetchOnInitialisation(unleashRuntimeTimeConfig.synchronousFetchOnInitialisation());

        if (unleashRuntimeTimeConfig.enableProxyAuthenticationByJvmProperties()) {
            builder.enableProxyAuthenticationByJvmProperties();
        }
        if (unleashRuntimeTimeConfig.disableMetrics()) {
            builder.disableMetrics();
        }
        if (unleashRuntimeTimeConfig.disablePolling()) {
            builder.disablePolling();
        }

        if (unleashSubscribers != null && unleashSubscribers.isResolvable()) {
            UnleashSubscriber unleashSubscriber = unleashSubscribers.get();
            LOGGER.debugf("Found UnleashSubscriber instance: %s", unleashSubscriber.getClass().getName());
            builder.subscriber(unleashSubscriber);
        }

        if (toggleBootstrapProviders != null && toggleBootstrapProviders.isResolvable()) {
            ToggleBootstrapProvider toggleBootstrapProvider = toggleBootstrapProviders.get();
            LOGGER.debugf("Found ToggleBootstrapProvider instance: %s",
                    toggleBootstrapProvider.getClass().getName());
            builder.toggleBootstrapProvider(toggleBootstrapProvider);
        }

        return new DefaultUnleash(builder.build());
    }
}
