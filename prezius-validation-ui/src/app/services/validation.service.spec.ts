import { of } from 'rxjs';
import { ValidationService } from './validation.service';
import { appEnvironment } from '../../environments/environment';
import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';

const makeHttpClient = (returnValue: any) => ({
  get: jest.fn().mockReturnValue(of(returnValue)),
  put: jest.fn().mockReturnValue(of(returnValue))
});

const makeValidation = (overrides: Partial<any> = {}) => ({
  id: 'v1',
  orderId: 'o1',
  positionId: 'p1',
  positionNumber: 1,
  status: 'CONFORM',
  controlSampleCount: 2,
  certificateCheckStatus: 'CHECK_NOT_REQUIRED',
  comments: null,
  ...overrides
});

describe('ValidationService', () => {
  let service: ValidationService;
  let httpClient: ReturnType<typeof makeHttpClient>;

  beforeEach(() => {
    httpClient = makeHttpClient([makeValidation()]);

    TestBed.configureTestingModule({
      providers: [
        ValidationService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(ValidationService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('orderId is null initially', () => {
    expect(service.orderId).toBeNull();
  });

  it('validations$ initially emits empty array', done => {
    service.validations$.subscribe(v => {
      expect(v).toEqual([]);
      done();
    });
  });

  describe('fetchValidationsByOrderId', () => {
    it('calls correct URL', () => {
      service.fetchValidationsByOrderId('my-order').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/my-order/validations`
      );
    });

    it('updates validations$ after fetch', done => {
      const validations = [makeValidation(), makeValidation({ id: 'v2' })];
      httpClient.get.mockReturnValue(of(validations));
      service.fetchValidationsByOrderId('o1').subscribe();
      service.validations$.subscribe(v => {
        expect(v).toEqual(validations);
        done();
      });
    });

    it('encodes the orderId in the URL', () => {
      service.fetchValidationsByOrderId('order/with/slash').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(expect.stringContaining('order%2Fwith%2Fslash'));
    });
  });

  describe('updateValidations', () => {
    it('calls PUT with correct URL and data', () => {
      const dto = { status: 'CONFORM', controlSampleCount: 3, comments: 'ok' };
      httpClient.put.mockReturnValue(of(makeValidation({ id: 'v1', ...dto })));
      service.updateValidations('v1', dto as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/validations/v1`, dto);
    });

    it('replaces the updated validation in validations$', done => {
      const original = [makeValidation({ id: 'v1' }), makeValidation({ id: 'v2' })];
      httpClient.get.mockReturnValue(of(original));
      service.fetchValidationsByOrderId('o1').subscribe();

      const updated = makeValidation({ id: 'v1', controlSampleCount: 10 });
      httpClient.put.mockReturnValue(of(updated));
      service.updateValidations('v1', {} as any).subscribe();

      service.validations$.subscribe(validations => {
        expect(validations.find((v: any) => v.id === 'v1')?.controlSampleCount).toBe(10);
        expect(validations.find((v: any) => v.id === 'v2')).toBeTruthy();
        done();
      });
    });

    it('encodes the id in the URL', () => {
      httpClient.put.mockReturnValue(of(makeValidation()));
      service.updateValidations('v/1', {} as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(expect.stringContaining('v%2F1'), expect.anything());
    });
  });
});
