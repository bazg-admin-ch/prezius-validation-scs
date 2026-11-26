import { of } from 'rxjs';
import { MaterialExamService } from './material-exam.service';
import { appEnvironment } from '../../environments/environment';
import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';

const makeHttpClient = (returnValue: any) => ({
  get: jest.fn().mockReturnValue(of(returnValue)),
  put: jest.fn().mockReturnValue(of(returnValue))
});

const makeMaterialExam = (overrides: Partial<any> = {}) => ({
  id: 'me1',
  orderId: 'o1',
  positionId: 'p1',
  positionNumber: 1,
  status: 'CONFORM',
  screeningTestCount: 3,
  recommendedScreeningTestCount: 7,
  destructiveAnalysisRequired: false,
  certificateRequiredByEmployee: false,
  certificateRequiredBySystem: false,
  comments: null,
  ...overrides
});

describe('MaterialExamService', () => {
  let service: MaterialExamService;
  let httpClient: ReturnType<typeof makeHttpClient>;

  beforeEach(() => {
    httpClient = makeHttpClient([makeMaterialExam()]);

    TestBed.configureTestingModule({
      providers: [
        MaterialExamService,
        {
          provide: HttpClient,
          useValue: httpClient
        }
      ]
    });

    service = TestBed.inject(MaterialExamService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('materialExams$ initially emits empty array', done => {
    service.materialExams$.subscribe(exams => {
      expect(exams).toEqual([]);
      done();
    });
  });

  describe('fetchMaterialExams', () => {
    it('calls correct URL', () => {
      service.fetchMaterialExams('my-order').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/my-order/materialexams`
      );
    });

    it('updates materialExams$ after fetch', done => {
      const exams = [makeMaterialExam(), makeMaterialExam({ id: 'me2' })];
      httpClient.get.mockReturnValue(of(exams));
      service.fetchMaterialExams('o1').subscribe();
      service.materialExams$.subscribe(e => {
        expect(e).toEqual(exams);
        done();
      });
    });

    it('encodes the orderId in the URL', () => {
      service.fetchMaterialExams('order/with/slash').subscribe();
      expect(httpClient.get).toHaveBeenCalledWith(expect.stringContaining('order%2Fwith%2Fslash'));
    });
  });

  describe('updateMaterialExams', () => {
    it('calls PUT with correct URL and data', () => {
      const dto = {
        status: 'CONFORM',
        screeningTestCount: 5,
        destructiveAnalysisRequired: true,
        certificateRequiredByEmployee: false,
        comments: null
      };
      httpClient.put.mockReturnValue(of(makeMaterialExam({ id: 'me1', ...dto })));
      service.updateMaterialExams('me1', dto as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(`${appEnvironment.BACKEND_SERVICE_API}api/ui/materialexams/me1`, dto);
    });

    it('replaces the updated exam in materialExams$', done => {
      const original = [makeMaterialExam({ id: 'me1' }), makeMaterialExam({ id: 'me2' })];
      httpClient.get.mockReturnValue(of(original));
      service.fetchMaterialExams('o1').subscribe();

      const updated = makeMaterialExam({ id: 'me1', screeningTestCount: 9 });
      httpClient.put.mockReturnValue(of(updated));
      service.updateMaterialExams('me1', {} as any).subscribe();

      service.materialExams$.subscribe(exams => {
        expect(exams.find((e: any) => e.id === 'me1')?.screeningTestCount).toBe(9);
        expect(exams.find((e: any) => e.id === 'me2')).toBeTruthy();
        done();
      });
    });

    it('encodes the id in the URL', () => {
      httpClient.put.mockReturnValue(of(makeMaterialExam()));
      service.updateMaterialExams('me/1', {} as any).subscribe();
      expect(httpClient.put).toHaveBeenCalledWith(expect.stringContaining('me%2F1'), expect.anything());
    });
  });
});
