import { Component, OnInit, inject } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { ValidationService } from '../../services/validation.service';
import {
  QdFormInputConfiguration,
  QdFormRadioButtonsConfiguration,
  QdFormTextAreaConfiguration
} from '@quadrel-enterprise-ui/framework';
import { ValidationUpdateDto } from '../../models/ValidationUpdateDto';
import { Validation } from '../../models/Validation';
import { ComplaintService } from '../../services/complaint.service';
import { ExamStatus } from '../../enums/ExamStatus';
import { QdFormBuilder, QdValidators, QdSectionConfig } from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { CertificateCheckStatus } from '../../enums/CertificateCheckStatus';

@Component({
  selector: 'app-validation-form',
  templateUrl: './validation-form.component.html',
  standalone: false
})
export class ValidationFormComponent implements OnInit {
  private fb = inject(QdFormBuilder);
  dialogRef = inject<DialogRef<ValidationFormComponent>>(DialogRef);
  private validationService = inject(ValidationService);
  private complaintService = inject(ComplaintService);

  validation: Validation = this.dialogRef.config.data.validation;
  form: FormGroup;

  ngOnInit(): void {
    this.form = this.fb.group({
      status: [
        this.validation.status,
        [QdValidators.pattern(ExamStatus.CONFORM + '|' + ExamStatus.NOT_CONFORM), QdValidators.required()]
      ],
      controlSampleCount: [
        this.validation.controlSampleCount,
        [QdValidators.min(0), QdValidators.max(50), QdValidators.pattern(/^\d+$/)]
      ],
      comments: [this.validation.comments]
    });
  }

  controlDataSectionConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.validations.form.title' }
  };

  controlSampleCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.validations.form.controlSampleCount.label' }
  };

  statusRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.validations.form.status.label' },
    align: 'horizontal',
    options: [
      {
        i18n: 'i18n.prezius.validation.validations.form.status.options.' + ExamStatus.CONFORM,
        value: ExamStatus.CONFORM,
        disabled: this.statusRadioButtonsDisabled()
      },
      {
        i18n: 'i18n.prezius.validation.validations.form.status.options.' + ExamStatus.NOT_CONFORM,
        value: ExamStatus.NOT_CONFORM,
        disabled: this.statusRadioButtonsDisabled()
      }
    ]
  };

  commentsInputConfig: QdFormTextAreaConfiguration = {
    label: { i18n: 'i18n.prezius.validation.validations.form.comments.label' },
    rows: 5
  };

  submitForm(): void {
    const validationData: ValidationUpdateDto = {
      status: this.form.get('status')?.value,
      controlSampleCount: this.form.get('controlSampleCount')?.value,
      comments: this.form.get('comments')?.value
    };
    this.validationService
      .updateValidations(this.validation.id, validationData)
      .subscribe(() => this.complaintService.fetchComplaints(this.validation.orderId).subscribe());
    this.closeDialog();
  }

  closeDialog(): void {
    this.dialogRef.close(null);
  }

  private statusRadioButtonsDisabled(): boolean {
    return this.validation.certificateCheckStatus === CertificateCheckStatus.CHECK_REQUIRED;
  }
}
