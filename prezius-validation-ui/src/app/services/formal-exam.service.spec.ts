import { of } from 'rxjs';
import { FormalExamService } from './formal-exam.service';
import { appEnvironment } from '../../environments/environment';
import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';

const makeHttpClient = (returnValue: any) => ({
  get: jest.fn().mockReturnValue(of(returnValue)),
  put: jest.fn().mockReturnValue(of(returnValue))
});

const makeFormalExam = (overrides: Partial<any> = {}) => ({
  id: 'fe1',
  orderId: 'o1',
  positionId: 'p1',
  positionNumber: 1,
  status: 'CONFORM',
  examCount: 1,
  positionPieceCount: 5,
  comments: null,
  responsibilityMark: '1234',
  ...overrides
});

describe('FormalExamService', () => {
  let service: FormalExamService;
  let httpClient: ReturnType<typeof makeHttpClient>;

  beforeEach(() => {
    httpClient = makeHttpClient([makeFormalExam()]);

    TestBed.configureTestingModule({
      providers: [
        FormalExamService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(FormalExamService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('formalExams$ initially emits empty array', done => {
    service.formalExams$.subscribe(exams => {
      expect(exams).toEqual([]);
      done();
    });
  });

  describe('fetchFormalExams', () => {
    it('calls correct URL', () => {
      service.fetchFormalExams('my-order').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/my-order/formalexams`
      );
    });

    it('updates formalExams$ after fetch', done => {
      const exams = [makeFormalExam(), makeFormalExam({ id: 'fe2' })];
      httpClient.get.mockReturnValue(of(exams));
      service.fetchFormalExams('o1').subscribe();
      service.formalExams$.subscribe(e => {
        expect(e).toEqual(exams);
        done();
      });
    });

    it('encodes the orderId in the URL', () => {
      service.fetchFormalExams('order/with/slash').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(expect.stringContaining('order%2Fwith%2Fslash'));
    });
  });

  describe('updateFormalExam', () => {
    it('calls PUT with correct URL and data', () => {
      const dto = { status: 'CONFORM', examCount: 2, comments: 'test' };
      httpClient.put.mockReturnValue(of(makeFormalExam({ id: 'fe1', ...dto })));
      service.updateFormalExam('fe1', dto as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/formalexams/fe1`, dto);
    });

    it('replaces the updated exam in formalExams$', done => {
      const original = [makeFormalExam({ id: 'fe1' }), makeFormalExam({ id: 'fe2' })];
      httpClient.get.mockReturnValue(of(original));
      service.fetchFormalExams('o1').subscribe();

      const updated = makeFormalExam({ id: 'fe1', examCount: 10 });
      httpClient.put.mockReturnValue(of(updated));
      service.updateFormalExam('fe1', {} as any).subscribe();

      service.formalExams$.subscribe(exams => {
        expect(exams.find((e: any) => e.id === 'fe1')?.examCount).toBe(10);
        expect(exams.find((e: any) => e.id === 'fe2')).toBeTruthy();
        done();
      });
    });

    it('encodes the id in the URL', () => {
      httpClient.put.mockReturnValue(of(makeFormalExam()));
      service.updateFormalExam('fe/1', {} as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(expect.stringContaining('fe%2F1'), expect.anything());
    });
  });
});
