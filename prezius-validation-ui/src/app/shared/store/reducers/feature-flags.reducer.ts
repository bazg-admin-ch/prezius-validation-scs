import { createReducer, on } from '@ngrx/store';
import { featureFlagsReceived, loadFeatureFlagsFailed } from '../actions/feature-flag.action';
import { FeatureFlags } from '../../../enums/FeatureFlags';

export const initialFeatureFlagsState: FeatureFlags = {
  PREZIUS_3_0: false
} as FeatureFlags;

export const featureFlagsReducer = createReducer(
  initialFeatureFlagsState,
  on(featureFlagsReceived, (state: FeatureFlags, { featureFlags }: { featureFlags: FeatureFlags }): FeatureFlags => ({
    ...state,
    ...featureFlags
  })),
  on(
    loadFeatureFlagsFailed,
    (state: FeatureFlags, { error }: { error: unknown }): FeatureFlags =>
      ({
        ...state,
        error
      }) as FeatureFlags
  )
);
