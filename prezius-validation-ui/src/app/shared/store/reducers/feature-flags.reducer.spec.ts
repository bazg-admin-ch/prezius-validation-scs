import { FeatureFlags } from '../../../enums/FeatureFlags';
import { featureFlagsReceived, loadFeatureFlagsFailed } from '../actions/feature-flag.action';
import { featureFlagsReducer, initialFeatureFlagsState } from './feature-flags.reducer';

describe('FeatureFlag Reducer Test', (): void => {
  it('should set the initial state of the feature flags', (): void => {
    const action = {
      PREZIUS_3_0: false
    } as any;
    const state = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toBe(initialFeatureFlagsState);
  });

  it('should update the state of the feature flags', (): void => {
    const featureFlags: FeatureFlags = {
      PREZIUS_3_0: true
    };
    const action = featureFlagsReceived({ featureFlags });
    const state = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toStrictEqual(featureFlags);
  });

  it('should keep the existing feature flags when loading fails', (): void => {
    const state = featureFlagsReducer(
      {
        PREZIUS_3_0: true
      },
      loadFeatureFlagsFailed({ error: new Error('Could not load feature flags') })
    );

    expect(state).toMatchObject({
      PREZIUS_3_0: true
    });
  });
});
