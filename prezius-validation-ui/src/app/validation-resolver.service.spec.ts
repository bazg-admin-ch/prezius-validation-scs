import { of } from 'rxjs';
import { ValidationResolverService } from './validation-resolver.service';
import { TestBed } from '@angular/core/testing';
import { ValidationService } from './services/validation.service';

describe('ValidationResolverService', () => {
  let service: ValidationResolverService;
  let validationService: { fetchValidationsByOrderId: jest.Mock; orderId: string | null };

  beforeEach(() => {
    validationService = {
      fetchValidationsByOrderId: jest.fn().mockReturnValue(of([])),
      orderId: null
    };

    TestBed.configureTestingModule({
      providers: [
        ValidationResolverService,
        {
          provide: ValidationService,
          useValue: validationService
        }
      ]
    });

    service = TestBed.inject(ValidationResolverService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('resolve() sets validationService.orderId from queryParams', () => {
    const route = { queryParams: { 'order-id': 'ORDER-55' } } as any;
    service.resolve(route);
    expect(validationService.orderId).toBe('ORDER-55');
  });

  it('resolve() calls fetchValidationsByOrderId with order-id from queryParams', () => {
    const route = { queryParams: { 'order-id': 'ORDER-55' } } as any;
    service.resolve(route);
    expect(validationService.fetchValidationsByOrderId).toHaveBeenCalledWith('ORDER-55');
  });

  it('resolve() returns the observable from fetchValidationsByOrderId', done => {
    const validations = [{ id: 'v1' }];
    validationService.fetchValidationsByOrderId.mockReturnValue(of(validations));
    const route = { queryParams: { 'order-id': 'ORDER-1' } } as any;
    service.resolve(route).subscribe(result => {
      expect(result).toEqual(validations);
      done();
    });
  });
});
