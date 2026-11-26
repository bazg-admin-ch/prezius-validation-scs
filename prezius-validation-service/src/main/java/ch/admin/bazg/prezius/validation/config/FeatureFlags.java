package ch.admin.bazg.prezius.validation.config;

import org.togglz.core.Feature;
import org.togglz.core.context.FeatureContext;

public enum FeatureFlags implements Feature {
    PREZIUS_3_0;

    @Override
    public boolean isActive() {
        return FeatureContext.getFeatureManager().isActive(this);
    }

}
