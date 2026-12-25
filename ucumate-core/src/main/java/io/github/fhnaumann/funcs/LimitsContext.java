package io.github.fhnaumann.funcs;

import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.configuration.Limits;

import java.util.function.Supplier;

/**
 * The limits that apply to the current call. {@link UCUMService} sets its own limits for the duration of a call, because the
 * services it delegates to are shared between instances. Without a {@link UCUMService} the global configuration is used.
 *
 * @author Felix Naumann
 */
final class LimitsContext {

    private static final ThreadLocal<Limits> CURRENT = new ThreadLocal<>();

    private LimitsContext() {
    }

    static Limits get() {
        Limits limits = CURRENT.get();
        return limits != null ? limits : ConfigurationRegistry.get().getLimits();
    }

    static <T> T callWith(Limits limits, Supplier<T> call) {
        Limits previous = CURRENT.get();
        CURRENT.set(limits);
        try {
            return call.get();
        } finally {
            if(previous != null) {
                CURRENT.set(previous);
            }
            else {
                CURRENT.remove();
            }
        }
    }
}
