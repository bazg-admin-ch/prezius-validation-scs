import { of } from 'rxjs';
import { DialogRef } from '@angular/cdk/dialog';
import { FormalExamFormComponent } from './formal-exam-form.component';
import { ExamStatus } from '../../enums/ExamStatus';
import { MockQdFormBuilder } from '../../test/mock-qd-form-builder';
import { FeatureFlags } from '../../enums/FeatureFlags';
import { TestBed } from '@angular/core/testing';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { FormalExamService } from '../../services/formal-exam.service';
import { ComplaintService } from '../../services/complaint.service';
import { FeatureFlagsService } from '../../feature-flag.service';

// ---- Mocks for services ----
class FormalExamServiceMock {
  updateFormalExam = jest.fn().mockReturnValue(of(void 0));
}
class ComplaintServiceMock {
  fetchComplaints = jest.fn().mockReturnValue(of(void 0));
}
class FeatureFlagsServiceMock {
  flags: FeatureFlags = {} as FeatureFlags;
  setFlags(flags: Partial<FeatureFlags>) {
    this.flags = flags as FeatureFlags;
  }
  getFeatureFlags = jest.fn().mockImplementation(() => of(this.flags));
}

// ---- Helper factory ----
const makeFormalExam = (overrides: Partial<any> = {}) => ({
  id: 'fe-1',
  orderId: 'order-42',
  status: ExamStatus.CONFORM,
  examCount: 1,
  positionPieceCount: 5,
  comments: 'note',
  responsibilityMark: '1234',
  ...overrides
});

describe('FormalExamFormComponent', () => {
  let component: FormalExamFormComponent;
  let dialogRef: DialogRef<FormalExamFormComponent>;
  let formalExamService: FormalExamServiceMock;
  let complaintService: ComplaintServiceMock;
  let featureFlagsService: FeatureFlagsServiceMock;

  beforeEach(() => {
    const formalExam = makeFormalExam();

    dialogRef = {
      close: jest.fn(),
      config: { data: formalExam }
    } as any;

    formalExamService = new FormalExamServiceMock();
    complaintService = new ComplaintServiceMock();
    featureFlagsService = new FeatureFlagsServiceMock();

    TestBed.configureTestingModule({
      providers: [
        FormalExamFormComponent,
        {
          provide: QdFormBuilder,
          useValue: new MockQdFormBuilder()
        },
        {
          provide: DialogRef,
          useValue: dialogRef
        },
        {
          provide: FormalExamService,
          useValue: formalExamService
        },
        {
          provide: ComplaintService,
          useValue: complaintService
        },
        {
          provide: FeatureFlagsService,
          useValue: featureFlagsService
        }
      ]
    });

    component = TestBed.inject(FormalExamFormComponent);
    component.ngOnInit();
  });

  it('builds the form with initial values from dialog data', () => {
    expect(component.form).toBeTruthy();
    expect(component.form.get('status')?.value).toBe(ExamStatus.CONFORM);
    expect(component.form.get('examCount')?.value).toBe(1);
    expect(component.form.get('comments')?.value).toBe('note');
  });

  it('computes responsibilityMarkImgUrl using fosc.ch when FF is disabled', () => {
    featureFlagsService.setFlags({ PREZIUS_3_0: false });
    component.ngOnInit();
    expect(component.responsibilityMarkImgUrl).toBe('https://fosc.ch/static/marken/pv1234.png');
  });

  it('computes responsibilityMarkImgUrl using internal register endpoint', () => {
    featureFlagsService.setFlags({ PREZIUS_3_0: true });
    component.ngOnInit();
    expect(component.responsibilityMarkImgUrl).toContain('public-api/mark-images/RESPONSIBILITY_MARK/1234');
  });

  it('submitForm() sends DTO, refreshes complaints, and closes dialog', () => {
    component.form.patchValue({
      status: ExamStatus.NOT_CONFORM,
      examCount: 3,
      comments: 'updated'
    });

    component.submitForm();

    expect(formalExamService.updateFormalExam).toHaveBeenCalledWith('fe-1', {
      status: ExamStatus.NOT_CONFORM,
      examCount: 3,
      comments: 'updated'
    });
    expect(complaintService.fetchComplaints).toHaveBeenCalledWith('order-42');
    expect(dialogRef.close).toHaveBeenCalled();
  });

  it('closeDialog() closes the dialog', () => {
    component.closeDialog();
    expect(dialogRef.close).toHaveBeenCalled();
  });

  it('maps raw form values correctly into FormalExamUpdateDto shape', () => {
    // ensure mapping is stable across edits
    component.form.patchValue({ status: ExamStatus.CONFORM, examCount: 0, comments: '' });
    (formalExamService.updateFormalExam as jest.Mock).mockClear();

    component.submitForm();

    expect(formalExamService.updateFormalExam).toHaveBeenCalledWith('fe-1', {
      status: ExamStatus.CONFORM,
      examCount: 0,
      comments: ''
    });
  });
});
