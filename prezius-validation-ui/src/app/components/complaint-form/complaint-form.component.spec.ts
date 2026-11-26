import { of } from 'rxjs';
import { DialogRef } from '@angular/cdk/dialog';
import { ComplaintFormComponent } from './complaint-form.component';
import { MockQdFormBuilder } from '../../test/mock-qd-form-builder';
import { TestBed } from '@angular/core/testing';
import { ComplaintService } from '../../services/complaint.service';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';

// ---- Mocks for services ----
class ComplaintServiceMock {
  updateComplaint = jest.fn().mockReturnValue(of(void 0));
}

// ---- Helper factory ----
const makeComplaint = (overrides: Partial<any> = {}) => ({
  complaintId: 'cmp-1',
  orderId: 'order-1',
  // form-relevant fields:
  immediateCompliance: null as boolean | null, // intentionally null start
  contestedBatchCount: 0,
  contestedPieceCount: 0,
  complaintControlFeeHours: 0,
  description: 'initial description',
  positionBatchCount: 7,
  positionPieceCount: 25,
  ...overrides
});

describe('ComplaintFormComponent ', () => {
  let component: ComplaintFormComponent;
  let dialogRef: DialogRef<ComplaintFormComponent>;
  let complaintService: ComplaintServiceMock;

  function createComponentWithData(complaint: any): ComplaintFormComponent {
    dialogRef = {
      close: jest.fn(),
      config: {
        data: complaint
      }
    } as any;

    TestBed.resetTestingModule();

    TestBed.configureTestingModule({
      providers: [
        ComplaintFormComponent,
        {
          provide: QdFormBuilder,
          useValue: new MockQdFormBuilder()
        },
        {
          provide: DialogRef,
          useValue: dialogRef
        },
        {
          provide: ComplaintService,
          useValue: complaintService
        }
      ]
    });

    const createdComponent = TestBed.inject(ComplaintFormComponent);

    createdComponent.ngOnInit();

    return createdComponent;
  }

  beforeEach(() => {
    complaintService = new ComplaintServiceMock();
    component = createComponentWithData(makeComplaint());
  });

  it('builds the form with initial values from dialog data', () => {
    expect(component.form).toBeTruthy();

    // immediateCompliance is null -> control should be null (string conversion is skipped for null)
    expect(component.form.get('immediateCompliance')?.value).toBeNull();

    expect(component.form.get('contestedBatchCount')?.value).toBe(0);
    expect(component.form.get('contestedPieceCount')?.value).toBe(0);
    expect(component.form.get('complaintControlFeeHours')?.value).toBe(0);
    expect(component.form.get('description')?.value).toBe('initial description');
  });

  it('sets hint configs for contested counts to "Max. <value>" and enables them', () => {
    // ngOnInit sets these based on positionBatchCount / positionPieceCount
    expect(component.contestedBatchCountInputConfig.hint.disabled).toBe(false);
    expect(component.contestedPieceCountInputConfig.hint.disabled).toBe(false);

    expect(component.contestedBatchCountInputConfig.hint.i18n).toBe('Max. 7');
    expect(component.contestedPieceCountInputConfig.hint.i18n).toBe('Max. 25');
  });

  it('submitForm() maps immediateCompliance "true" to boolean true', () => {
    component.form.patchValue({
      immediateCompliance: 'true',
      contestedBatchCount: 3,
      contestedPieceCount: 8,
      complaintControlFeeHours: 1.5,
      description: 'updated'
    });

    component.submitForm();

    expect(complaintService.updateComplaint).toHaveBeenCalledWith('cmp-1', {
      immediateCompliance: true,
      contestedBatchCount: 3,
      contestedPieceCount: 8,
      complaintControlFeeHours: 1.5,
      description: 'updated'
    });
    expect(dialogRef.close).toHaveBeenCalled();
  });

  it('submitForm() maps immediateCompliance "false" to boolean false', () => {
    (complaintService.updateComplaint as jest.Mock).mockClear();

    component.form.patchValue({
      immediateCompliance: 'false',
      contestedBatchCount: 1,
      contestedPieceCount: 2,
      complaintControlFeeHours: 0.25,
      description: 'no'
    });

    component.submitForm();

    expect(complaintService.updateComplaint).toHaveBeenCalledWith('cmp-1', {
      immediateCompliance: false,
      contestedBatchCount: 1,
      contestedPieceCount: 2,
      complaintControlFeeHours: 0.25,
      description: 'no'
    });
  });

  it('submitForm() maps immediateCompliance null/undefined to boolean false (strict check)', () => {
    (complaintService.updateComplaint as jest.Mock).mockClear();

    // ensure it’s null explicitly (already is after init, but we make it explicit)
    component.form.patchValue({
      immediateCompliance: null,
      contestedBatchCount: 0,
      contestedPieceCount: 0,
      complaintControlFeeHours: 0,
      description: ''
    });

    component.submitForm();

    // since component does === 'true', null -> false
    expect(complaintService.updateComplaint).toHaveBeenCalledWith('cmp-1', {
      immediateCompliance: false,
      contestedBatchCount: 0,
      contestedPieceCount: 0,
      complaintControlFeeHours: 0,
      description: ''
    });
  });

  it('closeDialog() closes the dialog', () => {
    component.closeDialog();
    expect(dialogRef.close).toHaveBeenCalled();
  });

  it('keeps string-to-number values as provided (no unintended casting)', () => {
    (complaintService.updateComplaint as jest.Mock).mockClear();

    // Provide numbers to match DTO expectations
    component.form.patchValue({
      immediateCompliance: 'true',
      contestedBatchCount: 5,
      contestedPieceCount: 10,
      complaintControlFeeHours: 2,
      description: 'ok'
    });

    component.submitForm();

    expect(complaintService.updateComplaint).toHaveBeenCalledWith('cmp-1', {
      immediateCompliance: true,
      contestedBatchCount: 5,
      contestedPieceCount: 10,
      complaintControlFeeHours: 2,
      description: 'ok'
    });
  });

  describe('when immediateCompliance is not null', () => {
    beforeEach(() => {
      component = createComponentWithData(
        makeComplaint({
          immediateCompliance: true
        })
      );
    });

    it('initializes form with immediateCompliance converted to string', () => {
      expect(component.form.get('immediateCompliance')?.value).toBe('true');
    });
  });

  describe('when contestedBatchCount, contestedPieceCount and complaintControlFeeHours are null', () => {
    beforeEach(() => {
      component = createComponentWithData(
        makeComplaint({
          contestedBatchCount: null,
          contestedPieceCount: null,
          complaintControlFeeHours: null
        })
      );
    });

    it('initializes form with fallback 0 for null numeric fields', () => {
      expect(component.form.get('contestedBatchCount')?.value).toBe(0);
      expect(component.form.get('contestedPieceCount')?.value).toBe(0);
      expect(component.form.get('complaintControlFeeHours')?.value).toBe(0);
    });
  });
});
