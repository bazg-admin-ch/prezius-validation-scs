import { of, Subject } from 'rxjs';
import { DialogRef } from '@angular/cdk/dialog';
import { MaterialExamFormComponent } from './material-exam-form.component';
import { ExamStatus } from '../../enums/ExamStatus';
import { MockQdFormBuilder } from '../../test/mock-qd-form-builder';
import { TestBed } from '@angular/core/testing';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { MaterialExamService } from '../../services/material-exam.service';
import { ValidationService } from '../../services/validation.service';
import { FormalExamService } from '../../services/formal-exam.service';
import { ComplaintService } from '../../services/complaint.service';
import { TranslateService } from '@ngx-translate/core';

// ---- Mocks for dependencies ----
const makeMaterialExam = (overrides: Partial<any> = {}) => ({
  id: 'mx-1',
  orderId: 'order-1',
  positionId: 'pos-1',
  status: ExamStatus.CONFORM,
  destructiveAnalysisRequired: false,
  screeningTestCount: 1,
  certificateRequiredByEmployee: false,
  certificateRequiredBySystem: false,
  comments: 'Some comment',
  recommendedScreeningTestCount: 2,
  recommendedAnalysisCount: 1,
  hasReferencedAnalysisOrder: false,
  ...overrides
});

describe('MaterialExamFormComponent', () => {
  let component: MaterialExamFormComponent;

  // service doubles
  let dialogRef: DialogRef<MaterialExamFormComponent>;
  let materialExamService: any;
  let validationService: any;
  let formalExamService: any;
  let complaintService: any;
  let translateService: any;

  let langChange$: Subject<any>;

  function createComponentWithData(materialExam: any): MaterialExamFormComponent {
    dialogRef = {
      close: jest.fn(),
      config: {
        data: {
          materialExam
        }
      }
    } as any;

    TestBed.resetTestingModule();

    TestBed.configureTestingModule({
      providers: [
        MaterialExamFormComponent,
        {
          provide: QdFormBuilder,
          useValue: new MockQdFormBuilder()
        },
        {
          provide: DialogRef,
          useValue: dialogRef
        },
        {
          provide: MaterialExamService,
          useValue: materialExamService
        },
        {
          provide: ValidationService,
          useValue: validationService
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
          provide: TranslateService,
          useValue: translateService
        }
      ]
    });

    const createdComponent = TestBed.inject(MaterialExamFormComponent);

    createdComponent.ngOnInit();

    return createdComponent;
  }

  beforeEach(() => {
    langChange$ = new Subject<any>();
    // default exam used in most tests
    const materialExam = makeMaterialExam();

    dialogRef = {
      close: jest.fn(),
      config: { data: { materialExam } }
    } as any;

    materialExamService = {
      updateMaterialExams: jest.fn().mockReturnValue(of(void 0)),
      fetchMaterialExams: jest.fn().mockReturnValue(of(void 0))
    };

    validationService = {
      fetchValidationsByOrderId: jest.fn().mockReturnValue(of(void 0))
    };

    formalExamService = {
      fetchFormalExams: jest.fn().mockReturnValue(of(void 0))
    };

    complaintService = {
      fetchComplaints: jest.fn().mockReturnValue(of(void 0))
    };

    translateService = {
      instant: jest.fn().mockReturnValue('Recommended'),
      onLangChange: langChange$
    };

    component = createComponentWithData(materialExam);
  });

  it('should build the form with initial values from materialExam', () => {
    expect(component.form).toBeTruthy();
    expect(component.form.get('status')?.value).toBe(ExamStatus.CONFORM);
    expect(component.form.get('screeningTestCount')?.value).toBe(1);
    expect(component.form.get('destructiveAnalysisRequired')?.value).toBe('false');
    expect(component.form.get('certificateRequiredByEmployee')?.value).toBe('false');
    expect(component.form.get('comments')?.value).toBe('Some comment');
  });

  it('should expose translated recommendation hints', () => {
    // initial call during ngOnInit
    expect(translateService.instant).toHaveBeenCalledWith('i18n.prezius.validation.materialExams.recommended');
    expect(component.screeningTestCountInputConfig.hint.disabled).toBe(false);
    expect(component.destructiveAnalysisRequiredRadioButtonsConfig.hint.disabled).toBe(false);

    // the i18n strings should include the recommended counts
    expect(component.screeningTestCountInputConfig.hint.i18n).toContain('2'); // recommendedScreeningTestCount
    expect(component.destructiveAnalysisRequiredRadioButtonsConfig.hint.i18n).toContain('1'); // recommendedAnalysisCount

    // simulate language change to ensure it refreshes
    (translateService.instant as jest.Mock).mockReturnValue('Empfohlen');
    langChange$.next({ lang: 'de' });
    expect(component.screeningTestCountInputConfig.hint.i18n).toContain('Empfohlen');
  });

  it('disables the "no" option when certificate is required by system (at config build time)', () => {
    // With default exam certificateRequiredBySystem=false → not disabled
    expect(component.certificateRequiredByEmployeeRadioButtonsConfig.options[1].disabled).toBe(false);

    // Recreate component with system-required=true to verify disabled flag
    const exam = makeMaterialExam({ certificateRequiredBySystem: true });
    const cmp2 = createComponentWithData(exam);
    expect(cmp2.certificateRequiredByEmployeeRadioButtonsConfig.options[1].disabled).toBe(true);
  });

  describe('submitForm()', () => {
    it('submitForm() calls update and refreshes dependent resources, then closes the dialog', () => {
      component.form.patchValue({
        status: ExamStatus.NOT_CONFORM,
        destructiveAnalysisRequired: 'true',
        certificateRequiredByEmployee: 'true',
        screeningTestCount: 3,
        comments: 'Updated comment'
      });

      component.submitForm();

      // update called with DTO derived from the form
      expect(materialExamService.updateMaterialExams).toHaveBeenCalledWith('mx-1', {
        status: ExamStatus.NOT_CONFORM,
        screeningTestCount: 3,
        destructiveAnalysisRequired: true,
        certificateRequiredByEmployee: true,
        comments: 'Updated comment'
      });

      // follow-up refresh calls
      expect(complaintService.fetchComplaints).toHaveBeenCalledWith('order-1');
      expect(validationService.fetchValidationsByOrderId).toHaveBeenCalledWith('order-1');
      expect(formalExamService.fetchFormalExams).toHaveBeenCalledWith('order-1');
      expect(materialExamService.fetchMaterialExams).toHaveBeenCalledWith('order-1');

      // dialog closed
      expect(dialogRef.close).toHaveBeenCalled();
    });

    it('submitForm() forces certificateRequiredByEmployee=false when certificateRequiredBySystem=true', () => {
      // Recreate with system-required
      const exam = makeMaterialExam({ certificateRequiredBySystem: true });
      const cmp2 = createComponentWithData(exam);

      cmp2.form.patchValue({
        certificateRequiredByEmployee: 'true' // user tries to set true
      });

      cmp2.submitForm();

      expect(materialExamService.updateMaterialExams).toHaveBeenCalledWith(
        'mx-1',
        expect.objectContaining({
          certificateRequiredByEmployee: false // overridden by system requirement
        })
      );
    });
  });

  describe('maybeRedirectToCreateAnalysisOrderForm()', () => {
    it('when destructiveRequired is true and no referencedOrder, then open new tab', () => {
      // Re-init component so it picks the new feature flag value
      const matExam = makeMaterialExam({
        hasReferencedAnalysisOrder: false,
        positionId: 'pos-9'
      });
      const cmp = createComponentWithData(matExam);

      const openSpy = jest.spyOn(window, 'open').mockImplementation(() => null as any);

      // case 1: destructive required → should open
      cmp.maybeRedirectToCreateAnalysisOrderForm({
        status: ExamStatus.CONFORM,
        screeningTestCount: 1,
        destructiveAnalysisRequired: true,
        certificateRequiredByEmployee: false,
        comments: ''
      });

      expect(openSpy).toHaveBeenCalledWith(
        expect.stringContaining('views/create-analysis-order?hallmarkingPositionId=pos-9'),
        '_blank'
      );

      openSpy.mockRestore();
    });

    it('when destructiveRequired=false, then do not open new tab', () => {
      // Re-init component so it picks the new feature flag value
      const matExam = makeMaterialExam({
        hasReferencedAnalysisOrder: false,
        positionId: 'pos-9'
      });
      const cmp = createComponentWithData(matExam);

      const openSpy = jest.spyOn(window, 'open').mockImplementation(() => null as any);

      cmp.maybeRedirectToCreateAnalysisOrderForm({
        status: ExamStatus.CONFORM,
        screeningTestCount: 1,
        destructiveAnalysisRequired: false,
        certificateRequiredByEmployee: false,
        comments: ''
      });

      expect(openSpy).not.toHaveBeenCalled();
      openSpy.mockRestore();
    });

    it('when referencedOrder exists, then do not open new tab', () => {
      // Re-init component so it picks the new feature flag value
      const matExam = makeMaterialExam({
        hasReferencedAnalysisOrder: true,
        positionId: 'pos-9'
      });
      const cmp = createComponentWithData(matExam);

      const openSpy = jest.spyOn(window, 'open').mockImplementation(() => null as any);

      // case 1: destructive required → should open
      cmp.maybeRedirectToCreateAnalysisOrderForm({
        status: ExamStatus.CONFORM,
        screeningTestCount: 1,
        destructiveAnalysisRequired: true,
        certificateRequiredByEmployee: false,
        comments: ''
      });

      expect(openSpy).not.toHaveBeenCalled();
      openSpy.mockRestore();
    });
  });
});
