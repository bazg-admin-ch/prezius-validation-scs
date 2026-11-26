import { Component, OnInit, inject } from '@angular/core';
import {
  QdFormInputConfiguration,
  QdFormRadioButtonsConfiguration,
  QdFormTextAreaConfiguration
} from '@quadrel-enterprise-ui/framework';
import { QdFormBuilder, QdFormGroup, QdSectionConfig, QdValidators } from '@quadrel-enterprise-ui/framework';
import { FormalExamService } from '../../services/formal-exam.service';
import { FormalExamUpdateDto } from '../../models/FormalExamUpdateDto';
import { FormalExam } from '../../models/FormalExam';
import { ComplaintService } from '../../services/complaint.service';
import { DialogRef } from '@angular/cdk/dialog';
import { ExamStatus } from '../../enums/ExamStatus';
import { FeatureFlags } from '../../enums/FeatureFlags';
import { FeatureFlagsService } from '../../feature-flag.service';
import { serviceBaseURLs } from '../../../environments/environment';
import { take } from 'rxjs';

@Component({
  selector: 'app-formal-exam-form',
  templateUrl: './formal-exam-form.component.html',
  standalone: false
})
export class FormalExamFormComponent implements OnInit {
  private fb = inject(QdFormBuilder);
  private dialogRef = inject<DialogRef<FormalExamFormComponent>>(DialogRef);
  private formalExamService = inject(FormalExamService);
  private complaintService = inject(ComplaintService);
  private featureFlagsService = inject(FeatureFlagsService);

  form: QdFormGroup;
  formalExam: FormalExam = this.dialogRef.config.data;
  featureFlags: FeatureFlags = {} as FeatureFlags;

  controlConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.formalExams.form.title' }
  };
  markConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.formalExams.form.responsibilityMark' }
  };

  ngOnInit(): void {
    this.form = this.fb.group({
      status: [
        this.formalExam.status,
        [QdValidators.pattern(ExamStatus.CONFORM + '|' + ExamStatus.NOT_CONFORM), QdValidators.required()]
      ],
      examCount: [
        this.formalExam.examCount,
        [QdValidators.min(0), QdValidators.max(this.formalExam.positionPieceCount), QdValidators.pattern(/^\d+$/)]
      ],
      comments: [this.formalExam.comments]
    });
    this.featureFlagsService
      .getFeatureFlags()
      .pipe(take(1))
      .subscribe(flags => {
        this.featureFlags = flags;
      });
  }

  get responsibilityMarkImgUrl(): string {
    if (!this.featureFlags.PREZIUS_3_0) {
      return `https://fosc.ch/static/marken/pv${this.formalExam.responsibilityMark}.png`;
    }
    return `${serviceBaseURLs.register}public-api/mark-images/RESPONSIBILITY_MARK/${this.formalExam.responsibilityMark}`;
  }

  examCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.formalExams.form.examCount.label' },
    hint: {
      i18n: '',
      disabled: true
    }
  };
  statusRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.formalExams.form.status.label' },
    align: 'horizontal',
    hint: {
      i18n: '',
      disabled: true
    },
    options: [
      {
        i18n: 'i18n.prezius.validation.formalExams.form.status.options.' + ExamStatus.CONFORM,
        value: ExamStatus.CONFORM
      },
      {
        i18n: 'i18n.prezius.validation.formalExams.form.status.options.' + ExamStatus.NOT_CONFORM,
        value: ExamStatus.NOT_CONFORM
      }
    ]
  };
  commentsInputConfig: QdFormTextAreaConfiguration = {
    label: { i18n: 'i18n.prezius.validation.formalExams.form.comments.label' },
    hint: {
      i18n: '',
      disabled: true
    },
    rows: 5
  };

  submitForm(): void {
    const formalExamData: FormalExamUpdateDto = {
      status: this.form.get('status')?.value,
      examCount: this.form.get('examCount')?.value,
      comments: this.form.get('comments')?.value
    };

    this.formalExamService
      .updateFormalExam(this.formalExam.id, formalExamData)
      .subscribe(() => this.complaintService.fetchComplaints(this.formalExam.orderId).subscribe());
    this.closeDialog();
  }

  closeDialog(): void {
    this.dialogRef.close();
  }
}
