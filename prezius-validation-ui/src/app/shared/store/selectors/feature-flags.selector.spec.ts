import { FeatureFlags } from '../../../enums/FeatureFlags';
import { featureFlagsSelector, FF_PREZIUS_3_0 } from './feature-flags.selector';

describe('Feature flag selector', (): void => {
  it('should select the feature flags', (): void => {
    const featureFlags: FeatureFlags = {
      PREZIUS_3_0: true
    };

    expect(featureFlagsSelector.projector(featureFlags)).toStrictEqual(featureFlags);
  });

  it('should select PREZIUS_3_0', (): void => {
    const featureFlags: FeatureFlags = {
      PREZIUS_3_0: true
    };

    expect(FF_PREZIUS_3_0.projector(featureFlags)).toBe(true);
  });
});
