import { of } from 'rxjs';
import { TestBed } from '@angular/core/testing';
import { MaterialExamService } from './services/material-exam.service';
import { MaterialExamsResolverService } from './material-exams-resolver.service';

describe('MaterialExamsResolverService', () => {
  let service: MaterialExamsResolverService;
  let materialExamService: { fetchMaterialExams: jest.Mock };

  beforeEach(() => {
    materialExamService = { fetchMaterialExams: jest.fn().mockReturnValue(of([])) };

    TestBed.configureTestingModule({
      providers: [
        MaterialExamsResolverService,
        {
          provide: MaterialExamService,
          useValue: materialExamService
        }
      ]
    });

    service = TestBed.inject(MaterialExamsResolverService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('resolve() calls fetchMaterialExams with order-id from queryParams', () => {
    const route = { queryParams: { 'order-id': 'ORDER-77' } } as any;
    service.resolve(route);
    expect(materialExamService.fetchMaterialExams).toHaveBeenCalledWith('ORDER-77');
  });

  it('resolve() returns the observable from fetchMaterialExams', done => {
    const exams = [{ id: 'me1' }];
    materialExamService.fetchMaterialExams.mockReturnValue(of(exams));
    const route = { queryParams: { 'order-id': 'ORDER-1' } } as any;
    service.resolve(route).subscribe(result => {
      expect(result).toEqual(exams);
      done();
    });
  });
});
