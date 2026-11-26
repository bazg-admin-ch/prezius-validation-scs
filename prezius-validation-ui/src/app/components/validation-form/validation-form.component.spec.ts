import { of } from 'rxjs';
import { TestBed } from '@angular/core/testing';
import { DialogRef } from '@angular/cdk/dialog';
import { ValidationFormComponent } from './validation-form.component';
import { ExamStatus } from '../../enums/ExamStatus';
import { CertificateCheckStatus } from '../../enums/CertificateCheckStatus';
import { MockQdFormBuilder } from '../../test/mock-qd-form-builder';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { ValidationService } from '../../services/validation.service';
import { ComplaintService } from '../../services/complaint.service';

// --- Mocks for services ---
class ValidationServiceMock {
  updateValidations = jest.fn().mockReturnValue(of(void 0));
}
class ComplaintServiceMock {
  fetchComplaints = jest.fn().mockReturnValue(of(void 0));
}

// --- Helper factory ---
const makeValidation = (overrides: Partial<any> = {}) => ({
  id: 'val-1',
  orderId: 'order-9',
  status: ExamStatus.CONFORM,
  controlSampleCount: 3,
  comments: 'initial',
  certificateCheckStatus: CertificateCheckStatus.CHECK_NOT_REQUIRED, // default not CHECK_REQUIRED
  ...overrides
});

describe('ValidationFormComponent (class-only)', () => {
  let component: ValidationFormComponent;
  let dialogRef: DialogRef<ValidationFormComponent>;
  let validationService: ValidationServiceMock;
  let complaintService: ComplaintServiceMock;

  function createComponentWithData(validationData: any) {
    dialogRef = { close: jest.fn(), config: { data: { validation: validationData } } } as any;
    validationService = new ValidationServiceMock();
    complaintService = new ComplaintServiceMock();

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        ValidationFormComponent,
        {
          provide: QdFormBuilder,
          useValue: new MockQdFormBuilder()
        },
        {
          provide: DialogRef,
          useValue: dialogRef
        },
        {
          provide: ValidationService,
          useValue: validationService
        },
        {
          provide: ComplaintService,
          useValue: complaintService
        }
      ]
    });

    component = TestBed.inject(ValidationFormComponent);
    component.ngOnInit();
  }
  beforeEach(() => {
    createComponentWithData(makeValidation());
  });

  it('builds the form with initial values from dialog data', () => {
    expect(component.form).toBeTruthy();
    expect(component.form.get('status')?.value).toBe(ExamStatus.CONFORM);
    expect(component.form.get('controlSampleCount')?.value).toBe(3);
    expect(component.form.get('comments')?.value).toBe('initial');
  });

  it('status radio options are disabled when certificate check is CHECK_REQUIRED', () => {
    // Recreate with CHECK_REQUIRED
    createComponentWithData(makeValidation({ certificateCheckStatus: CertificateCheckStatus.CHECK_REQUIRED }));

    // statusRadioButtonsConfig is built from statusRadioButtonsDisabled() at property init time,
    // which reads `this.validation.certificateCheckStatus`
    const opts = component.statusRadioButtonsConfig.options;
    expect(opts[0].disabled).toBe(true);
    expect(opts[1].disabled).toBe(true);

    // Recreate with OK → should be enabled
    createComponentWithData(makeValidation({ certificateCheckStatus: CertificateCheckStatus.CHECK_NOT_REQUIRED }));
    const opts2 = component.statusRadioButtonsConfig.options;
    expect(opts2[0].disabled).toBe(false);
    expect(opts2[1].disabled).toBe(false);
  });

  it('submitForm() sends DTO, refreshes complaints, and closes the dialog with null', () => {
    component.form.patchValue({
      status: ExamStatus.NOT_CONFORM,
      controlSampleCount: 11,
      comments: 'changed'
    });

    component.submitForm();

    expect(validationService.updateValidations).toHaveBeenCalledWith('val-1', {
      status: ExamStatus.NOT_CONFORM,
      controlSampleCount: 11,
      comments: 'changed'
    });
    expect(complaintService.fetchComplaints).toHaveBeenCalledWith('order-9');
    expect(dialogRef.close).toHaveBeenCalledWith(null);
  });

  it('closeDialog() closes with null', () => {
    component.closeDialog();
    expect(dialogRef.close).toHaveBeenCalledWith(null);
  });

  it('keeps numeric values as provided for controlSampleCount', () => {
    (validationService.updateValidations as jest.Mock).mockClear();
    component.form.patchValue({ controlSampleCount: 0, comments: '' });
    component.submitForm();

    expect(validationService.updateValidations).toHaveBeenCalledWith('val-1', {
      status: ExamStatus.CONFORM, // unchanged
      controlSampleCount: 0,
      comments: ''
    });
  });
});
