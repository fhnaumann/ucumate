package io.github.fhnaumann.configuration;

import io.github.fhnaumann.model.UcumVersion;

/**
 * @author Felix Naumann
 */
public record ValKey(String expression, FeatureFlags flags, UcumVersion version) {

    /**
     * @return The key for a persistent storage, with the feature flags of this key.
     */
    public String toStorageKey() {
        return FeatureFlags.toStorageKey(expression, flags, version);
    }

    /**
     * @deprecated Use {@link #toStorageKey()}. Other feature flags than the ones of this key store the value under the wrong key.
     */
    @Deprecated
    public String toStorageKey(FeatureFlags flags) {
        return FeatureFlags.toStorageKey(expression, flags, version);
    }

    public static ValKey fromStorageKey(String storageKey) {
        return FeatureFlags.fromStorageKey(storageKey);
    }

    public static ValKey of(String expression, UcumVersion version) {
        return new ValKey(expression, FeatureFlagsContext.get(), version);
    }
}
