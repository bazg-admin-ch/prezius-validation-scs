import { of } from 'rxjs';
import { TestBed } from '@angular/core/testing';
import { FormalExamService } from './services/formal-exam.service';
import { FormalExamsResolverService } from './formal-exams-resolver.service';

describe('FormalExamsResolverService', () => {
  let service: FormalExamsResolverService;
  let formalExamService: { fetchFormalExams: jest.Mock };

  beforeEach(() => {
    formalExamService = { fetchFormalExams: jest.fn().mockReturnValue(of([])) };

    TestBed.configureTestingModule({
      providers: [
        FormalExamsResolverService,
        {
          provide: FormalExamService,
          useValue: formalExamService
        }
      ]
    });

    service = TestBed.inject(FormalExamsResolverService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('resolve() calls fetchFormalExams with order-id from queryParams', () => {
    const route = { queryParams: { 'order-id': 'ORDER-99' } } as any;
    service.resolve(route);
    expect(formalExamService.fetchFormalExams).toHaveBeenCalledWith('ORDER-99');
  });

  it('resolve() returns the observable from fetchFormalExams', done => {
    const exams = [{ id: 'fe1' }];
    formalExamService.fetchFormalExams.mockReturnValue(of(exams));
    const route = { queryParams: { 'order-id': 'ORDER-1' } } as any;
    service.resolve(route).subscribe(result => {
      expect(result).toEqual(exams);
      done();
    });
  });
});
