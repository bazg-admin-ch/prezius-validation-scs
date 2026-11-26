import { of } from 'rxjs';
import { OrderService } from './order.service';
import { appEnvironment } from '../../environments/environment';
import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';

describe('OrderService', () => {
  let service: OrderService;
  let httpClient: { get: jest.Mock };

  beforeEach(() => {
    httpClient = {
      get: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        OrderService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(OrderService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('fetchOrderIdByBusinessId', () => {
    it('calls correct URL and maps orderId from response', done => {
      httpClient.get.mockReturnValue(of({ orderId: 'ORDER-123' }));
      service.fetchOrderIdByBusinessId('BIZ-001').subscribe(id => {
        expect(id).toBe('ORDER-123');
        done();
      });
      expect(httpClient.get).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/BIZ-001/id`);
    });

    it('encodes the businessId in the URL', () => {
      httpClient.get.mockReturnValue(of({ orderId: 'x' }));
      service.fetchOrderIdByBusinessId('BIZ/001').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(expect.stringContaining('BIZ%2F001'));
    });
  });
});
