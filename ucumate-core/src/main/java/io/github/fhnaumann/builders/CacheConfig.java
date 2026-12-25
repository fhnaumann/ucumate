package io.github.fhnaumann.builders;

import java.util.Properties;

/**
 * @author Felix Naumann
 */
public interface CacheConfig {

    interface FinishStep {
        Properties build();
    }

    interface CustomPreHeatStep extends FinishStep {
        FinishStep overrideDefaultPreHeatCodes(String customPreHeatCodesFilename);
        FinishStep addToDefaultPreHeatCodes(String customPreHeatCodesFilename);
    }

    interface PreHeatStep extends FinishStep {
        CustomPreHeatStep preHeat(boolean preHeat);
    }

    interface RecordStatsStep extends FinishStep, PreHeatStep {
        PreHeatStep recordStats(boolean recordStats);
    }

    interface SizeStep extends FinishStep, RecordStatsStep, PreHeatStep {
        RecordStatsStep size(int maxSize);
        RecordStatsStep size(int maxValSize, int maxCanonSize);
    }

    interface EnableStep {
        SizeStep enable();
        FinishStep disable();
    }

    public static EnableStep builder() {
        return new Builder();
    }

    public static class Builder implements EnableStep, SizeStep, RecordStatsStep, PreHeatStep, CustomPreHeatStep, FinishStep {

        private Properties props = new Properties();

        @Override
        public SizeStep enable() {
            props.setProperty("ucumate.cache.enable", "true");
            return this;
        }

        @Override
        public FinishStep disable() {
            props.setProperty("ucumate.cache.enable", "false");
            return this;
        }

        @Override
        public PreHeatStep recordStats(boolean recordStats) {
            props.setProperty("ucumate.cache.recordStats", Boolean.toString(recordStats));
            return this;
        }

        @Override
        public RecordStatsStep size(int maxSize) {
            return size(maxSize, maxSize);
        }

        @Override
        public RecordStatsStep size(int maxValSize, int maxCanonSize) {
            props.setProperty("ucumate.cache.maxCanonSize", Integer.toString(maxCanonSize));
            props.setProperty("ucumate.cache.maxValSize", Integer.toString(maxValSize));
            return this;
        }

        @Override
        public Properties build() {
            return props;
        }

        @Override
        public CustomPreHeatStep preHeat(boolean preHeat) {
            props.setProperty("ucumate.cache.preheat", Boolean.toString(preHeat));
            return this;
        }

        @Override
        public FinishStep overrideDefaultPreHeatCodes(String customPreHeatCodesFilename) {
            props.setProperty("ucumate.cache.preheat.override", "true");
            props.setProperty("ucumate.cache.preheat.codes", customPreHeatCodesFilename);
            return this;
        }

        @Override
        public FinishStep addToDefaultPreHeatCodes(String customPreHeatCodesFilename) {
            props.setProperty("ucumate.cache.preheat.override", "false");
            props.setProperty("ucumate.cache.preheat.codes", customPreHeatCodesFilename);
            return this;
        }
    }
}
