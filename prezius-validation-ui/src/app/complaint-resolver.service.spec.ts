import { of } from 'rxjs';
import { ComplaintResolverService } from './complaint-resolver.service';
import { HttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ComplaintService } from './services/complaint.service';

describe('ComplaintResolverService', () => {
  let service: ComplaintResolverService;
  let complaintService: { fetchComplaints: jest.Mock };
  let httpClient: any;

  beforeEach(() => {
    complaintService = { fetchComplaints: jest.fn().mockReturnValue(of([])) };
    httpClient = {};

    TestBed.configureTestingModule({
      providers: [
        ComplaintResolverService,
        {
          provide: HttpClient,
          useValue: httpClient
        },
        {
          provide: ComplaintService,
          useValue: complaintService
        }
      ]
    });

    service = TestBed.inject(ComplaintResolverService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('resolve() calls fetchComplaints with order-id from queryParams', () => {
    const route = { queryParams: { 'order-id': 'ORDER-42' } } as any;
    service.resolve(route);
    expect(complaintService.fetchComplaints).toHaveBeenCalledWith('ORDER-42');
  });

  it('resolve() returns the observable from fetchComplaints', done => {
    const complaints = [{ complaintId: 'c1' }];
    complaintService.fetchComplaints.mockReturnValue(of(complaints));
    const route = { queryParams: { 'order-id': 'ORDER-1' } } as any;
    service.resolve(route).subscribe(result => {
      expect(result).toEqual(complaints);
      done();
    });
  });
});
