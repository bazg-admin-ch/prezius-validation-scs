import { of } from 'rxjs';
import { ComplaintService } from './complaint.service';
import { appEnvironment } from '../../environments/environment';
import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';

const makeHttpClient = (returnValue: any) => ({
  get: jest.fn().mockReturnValue(of(returnValue)),
  put: jest.fn().mockReturnValue(of(returnValue))
});

const makeComplaint = (overrides: Partial<any> = {}) => ({
  complaintId: 'c1',
  orderId: 'o1',
  positionId: 'p1',
  positionNumber: 1,
  contestedBatchCount: 0,
  contestedPieceCount: 0,
  formalExamStatus: 'CONFORM',
  materialExamStatus: 'CONFORM',
  validationStatus: 'CONFORM',
  immediateCompliance: null,
  documentCount: 0,
  ...overrides
});

describe('ComplaintService', () => {
  let service: ComplaintService;
  let httpClient: ReturnType<typeof makeHttpClient>;

  beforeEach(() => {
    httpClient = makeHttpClient([makeComplaint()]);

    TestBed.configureTestingModule({
      providers: [
        ComplaintService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(ComplaintService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('complaints$ initially emits empty array', done => {
    service.complaints$.subscribe(c => {
      expect(c).toEqual([]);
      done();
    });
  });

  describe('fetchComplaints', () => {
    it('calls correct URL', () => {
      service.fetchComplaints('my-order').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/my-order/complaints`
      );
    });

    it('updates complaints$ after fetch', done => {
      const complaints = [makeComplaint(), makeComplaint({ complaintId: 'c2' })];
      httpClient.get.mockReturnValue(of(complaints));
      service.fetchComplaints('o1').subscribe();
      service.complaints$.subscribe(c => {
        expect(c).toEqual(complaints);
        done();
      });
    });

    it('encodes the orderId in the URL', () => {
      service.fetchComplaints('order/with/slash').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(expect.stringContaining('order%2Fwith%2Fslash'));
    });
  });

  describe('updateComplaint', () => {
    it('calls PUT with correct URL and data', () => {
      const dto = {
        immediateCompliance: true,
        contestedBatchCount: 1,
        contestedPieceCount: 2,
        complaintControlFeeHours: 0,
        description: 'x'
      };
      httpClient.put.mockReturnValue(of(makeComplaint({ complaintId: 'c1', ...dto })));
      service.updateComplaint('c1', dto as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/complaints/c1`, dto);
    });

    it('replaces the updated complaint in complaints$', done => {
      const original = [makeComplaint({ complaintId: 'c1' }), makeComplaint({ complaintId: 'c2' })];
      // seed the internal BehaviorSubject
      httpClient.get.mockReturnValue(of(original));
      service.fetchComplaints('o1').subscribe();

      const updated = makeComplaint({ complaintId: 'c1', contestedBatchCount: 5 });
      httpClient.put.mockReturnValue(of(updated));
      service.updateComplaint('c1', {} as any).subscribe();

      service.complaints$.subscribe(complaints => {
        expect(complaints.find((c: any) => c.complaintId === 'c1')?.contestedBatchCount).toBe(5);
        expect(complaints.find((c: any) => c.complaintId === 'c2')).toBeTruthy();
        done();
      });
    });

    it('encodes the id in the URL', () => {
      httpClient.put.mockReturnValue(of(makeComplaint()));
      service.updateComplaint('c/1', {} as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(expect.stringContaining('c%2F1'), expect.anything());
    });
  });
});
