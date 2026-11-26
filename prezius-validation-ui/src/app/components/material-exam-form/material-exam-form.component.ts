import { Component, OnInit, inject } from '@angular/core';
import {
  QdFormInputConfiguration,
  QdFormRadioButtonsConfiguration,
  QdFormTextAreaConfiguration
} from '@quadrel-enterprise-ui/framework';
import { MaterialExamUpdateDto } from '../../models/MaterialExamUpdateDto';
import { MaterialExamService } from '../../services/material-exam.service';
import { MaterialExam } from '../../models/MaterialExam';
import { ComplaintService } from '../../services/complaint.service';
import { ExamStatus } from '../../enums/ExamStatus';
import { TranslateService } from '@ngx-translate/core';
import { QdFormBuilder, QdFormGroup, QdSectionConfig, QdValidators } from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { ValidationService } from '../../services/validation.service';
import { take } from 'rxjs';
import { serviceBaseURLs } from '../../../environments/environment';
import { FormalExamService } from '../../services/formal-exam.service';

@Component({
  selector: 'app-material-exam-form',
  templateUrl: './material-exam-form.component.html',
  standalone: false
})
export class MaterialExamFormComponent implements OnInit {
  private readonly fb = inject(QdFormBuilder);
  readonly dialogRef = inject<DialogRef<MaterialExamFormComponent>>(DialogRef);
  private readonly materialExamService = inject(MaterialExamService);
  private readonly validationService = inject(ValidationService);
  private readonly formalExamService = inject(FormalExamService);
  private readonly complaintService = inject(ComplaintService);
  private readonly translateService = inject(TranslateService);

  form: QdFormGroup;
  materialExam: MaterialExam = this.dialogRef.config.data.materialExam;

  materialExamConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.materialExams.form.title' }
  };

  ngOnInit(): void {
    this.form = this.fb.group({
      status: [
        this.materialExam.status,
        [QdValidators.pattern(ExamStatus.CONFORM + '|' + ExamStatus.NOT_CONFORM), QdValidators.required()]
      ],
      destructiveAnalysisRequired: [this.materialExam.destructiveAnalysisRequired.toString()],
      screeningTestCount: [
        this.materialExam.screeningTestCount,
        [QdValidators.min(0), QdValidators.maxLength(2), QdValidators.pattern(/^\d+$/)]
      ],
      certificateRequiredByEmployee: [
        this.materialExam.certificateRequiredByEmployee || this.certificateRequiredBySystem() ? 'true' : 'false'
      ],
      comments: [this.materialExam.comments]
    });

    this.translateService.onLangChange.subscribe((): void => {
      this.updateRecommendationHints();
    });
    this.updateRecommendationHints();
  }

  screeningTestCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.materialExams.form.screeningTestCount.label' },
    hint: { i18n: '', disabled: true }
  };

  destructiveAnalysisRequiredRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.materialExams.form.analysisRequired.label' },
    hint: { i18n: '', disabled: true },
    align: 'horizontal',
    options: [
      { i18n: 'i18n.prezius.validation.materialExams.form.analysisRequired.options.yes', value: 'true' },
      {
        i18n: 'i18n.prezius.validation.materialExams.form.analysisRequired.options.no',
        value: 'false'
      }
    ]
  };

  statusRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.materialExams.form.status.label' },
    align: 'horizontal',
    options: [
      {
        i18n: 'i18n.prezius.validation.materialExams.form.status.options.' + ExamStatus.CONFORM,
        value: ExamStatus.CONFORM
      },
      {
        i18n: 'i18n.prezius.validation.materialExams.form.status.options.' + ExamStatus.NOT_CONFORM,
        value: ExamStatus.NOT_CONFORM
      }
    ]
  };

  certificateRequiredByEmployeeRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.materialExams.form.certificateRequiredByEmployee.label' },
    align: 'horizontal',
    options: [
      { i18n: 'i18n.prezius.validation.materialExams.form.certificateRequiredByEmployee.options.yes', value: 'true' },
      {
        i18n: 'i18n.prezius.validation.materialExams.form.certificateRequiredByEmployee.options.no',
        value: 'false',
        disabled: this.certificateRequiredBySystem()
      }
    ]
  };

  commentsInputConfig: QdFormTextAreaConfiguration = {
    label: { i18n: 'i18n.prezius.validation.materialExams.form.comments.label' },
    rows: 5
  };

  submitForm() {
    let certificateRequiredByEmployee: boolean = this.form.get('certificateRequiredByEmployee')?.value === 'true';
    let destructiveAnalysisRequired: boolean = this.form.get('destructiveAnalysisRequired')?.value === 'true';
    // The certificate can't be required by the employee if it was already required by the system.
    if (this.certificateRequiredBySystem()) {
      certificateRequiredByEmployee = false;
    }

    let materialExamData: MaterialExamUpdateDto = {
      status: this.form.get('status')?.value,
      screeningTestCount: this.form.get('screeningTestCount')?.value,
      destructiveAnalysisRequired: destructiveAnalysisRequired,
      certificateRequiredByEmployee: certificateRequiredByEmployee,
      comments: this.form.get('comments')?.value
    };
    this.materialExamService.updateMaterialExams(this.materialExam.id, materialExamData).subscribe((): void => {
      this.complaintService.fetchComplaints(this.materialExam.orderId).pipe(take(1)).subscribe();
      this.validationService.fetchValidationsByOrderId(this.materialExam.orderId).pipe(take(1)).subscribe();
      this.formalExamService.fetchFormalExams(this.materialExam.orderId).pipe(take(1)).subscribe();
      this.materialExamService.fetchMaterialExams(this.materialExam.orderId).pipe(take(1)).subscribe();
    });
    this.closeDialog();
    this.maybeRedirectToCreateAnalysisOrderForm(materialExamData);
  }

  closeDialog(): void {
    this.dialogRef.close();
  }

  updateRecommendationHints() {
    const translatedRecommendationHint = this.translateService.instant(
      'i18n.prezius.validation.materialExams.recommended'
    );
    this.screeningTestCountInputConfig.hint.disabled = false;
    this.destructiveAnalysisRequiredRadioButtonsConfig.hint.disabled = false;
    this.screeningTestCountInputConfig.hint.i18n =
      translatedRecommendationHint + ': ' + this.materialExam.recommendedScreeningTestCount.toString();
    this.destructiveAnalysisRequiredRadioButtonsConfig.hint.i18n =
      translatedRecommendationHint + ': ' + this.materialExam.recommendedAnalysisCount.toString();
  }

  private certificateRequiredBySystem(): boolean {
    return this.materialExam.certificateRequiredBySystem;
  }

  maybeRedirectToCreateAnalysisOrderForm(materialExamUpdateDto: MaterialExamUpdateDto): void {
    if (this.shouldRedirectToCreateAnalysisOrderForm(materialExamUpdateDto)) {
      const createOrderLink = `${serviceBaseURLs.order}views/create-analysis-order?hallmarkingPositionId=${this.materialExam.positionId}`;
      window.open(createOrderLink, '_blank');
    }
  }

  private shouldRedirectToCreateAnalysisOrderForm(materialExamUpdateDto: MaterialExamUpdateDto): boolean {
    return materialExamUpdateDto?.destructiveAnalysisRequired && !this.materialExam?.hasReferencedAnalysisOrder;
  }
}
