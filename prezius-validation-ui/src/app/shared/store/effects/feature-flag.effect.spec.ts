import { TestBed } from '@angular/core/testing';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { Observable, throwError } from 'rxjs';
import { TestScheduler } from 'rxjs/testing';
import { FeatureFlagsService } from '../../../feature-flag.service';
import { FeatureFlags } from '../../../enums/FeatureFlags';
import { featureFlagsReceived, loadFeatureFlags, loadFeatureFlagsFailed } from '../actions/feature-flag.action';
import { FeatureFlagEffect } from './feature-flag.effect';

describe('Feature Flag Effects', (): void => {
  let actions$: Observable<Action>;
  let mockFeatureFlagsService: { readonly getFeatureFlags: jest.Mock };
  let effects: FeatureFlagEffect;
  let testScheduler: TestScheduler;

  beforeEach((): void => {
    actions$ = new Observable<Action>();
    mockFeatureFlagsService = {
      getFeatureFlags: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        FeatureFlagEffect,
        provideMockActions(() => actions$),
        {
          provide: FeatureFlagsService,
          useValue: mockFeatureFlagsService
        }
      ]
    });

    effects = TestBed.inject(FeatureFlagEffect);
    testScheduler = new TestScheduler((actual: unknown, expected: unknown): void => {
      expect(actual).toEqual(expected);
    });
  });

  it('should dispatch the success action when request succeeds', (): void => {
    testScheduler.run(({ cold, hot, expectObservable }): void => {
      const featureFlags: FeatureFlags = {
        PREZIUS_3_0: true
      };

      actions$ = hot('-a', { a: loadFeatureFlags() });
      mockFeatureFlagsService.getFeatureFlags.mockReturnValue(cold('--a|', { a: featureFlags }));

      expectObservable(effects.loadFeatureFlags$).toBe('---b', {
        b: featureFlagsReceived({ featureFlags })
      });
    });
  });

  it('should dispatch the failed action when request fails', (): void => {
    testScheduler.run(({ hot, expectObservable }): void => {
      const mockError = new Error('Could not load feature flags');

      actions$ = hot('-a', { a: loadFeatureFlags() });
      mockFeatureFlagsService.getFeatureFlags.mockReturnValue(throwError(() => mockError));

      expectObservable(effects.loadFeatureFlags$).toBe('-b', {
        b: loadFeatureFlagsFailed({ error: mockError })
      });
    });
  });
});
