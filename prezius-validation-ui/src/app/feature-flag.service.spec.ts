import { of } from 'rxjs';
import { FeatureFlagsService } from './feature-flag.service';
import { appEnvironment } from '../environments/environment';
import { HttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';

describe('FeatureFlagsService', () => {
  let service: FeatureFlagsService;
  let httpClient: { get: jest.Mock };

  beforeEach(() => {
    httpClient = { get: jest.fn() };

    TestBed.configureTestingModule({
      providers: [
        FeatureFlagsService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(FeatureFlagsService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getFeatureFlags', () => {
    it('calls correct URL and returns feature flags', done => {
      const flags = { someFlag: true };
      httpClient.get.mockReturnValue(of(flags));
      service.getFeatureFlags().subscribe(result => {
        expect(result).toEqual(flags);
        done();
      });
      expect(httpClient.get).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/features`);
    });
  });
});
