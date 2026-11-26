import { Component, OnInit, inject } from '@angular/core';
import { Complaint } from '../../models/Complaint';
import { QdFormBuilder, QdFormGroup, QdSectionConfig, QdValidators } from '@quadrel-enterprise-ui/framework';
import { ComplaintService } from '../../services/complaint.service';
import { ComplaintUpdateDto } from '../../models/ComplaintUpdateDto';
import {
  QdFormInputConfiguration,
  QdFormRadioButtonsConfiguration,
  QdFormTextAreaConfiguration
} from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';

@Component({
  selector: 'app-complaint-form',
  templateUrl: './complaint-form.component.html',
  standalone: false
})
export class ComplaintFormComponent implements OnInit {
  private fb = inject(QdFormBuilder);
  private dialogRef = inject<DialogRef<ComplaintFormComponent>>(DialogRef);
  private complaintService = inject(ComplaintService);

  complaint: Complaint = this.dialogRef.config.data;

  form: QdFormGroup;

  ngOnInit(): void {
    this.form = this.fb.group({
      immediateCompliance: [
        this.complaint.immediateCompliance === null ? null : this.complaint.immediateCompliance.toString(),
        QdValidators.required()
      ],
      contestedBatchCount: [
        this.complaint.contestedBatchCount ?? 0,
        [QdValidators.min(0), QdValidators.max(this.complaint.positionBatchCount), QdValidators.pattern(/^\d+$/)]
      ],
      contestedPieceCount: [
        this.complaint.contestedPieceCount ?? 0,
        [QdValidators.min(0), QdValidators.max(this.complaint.positionPieceCount), QdValidators.pattern(/^\d+$/)]
      ],
      complaintControlFeeHours: [
        this.complaint.complaintControlFeeHours ?? 0,
        [QdValidators.min(0), QdValidators.max(20)]
      ],
      description: [this.complaint.description, QdValidators.required()]
    });

    this.contestedBatchCountInputConfig.hint.disabled = false;
    this.contestedPieceCountInputConfig.hint.disabled = false;
    this.contestedBatchCountInputConfig.hint.i18n = 'Max. ' + this.complaint.positionBatchCount.toString();
    this.contestedPieceCountInputConfig.hint.i18n = 'Max. ' + this.complaint.positionPieceCount.toString();
  }

  complaintSectionConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.complaints.form.title' }
  };
  immediateComplianceRadioButtonsConfig: QdFormRadioButtonsConfiguration = {
    label: { i18n: 'i18n.prezius.validation.complaints.form.immediateCompliance.label' },
    align: 'horizontal',
    hint: { i18n: 'i18n.prezius.validation.complaints.form.immediateCompliance.hint' },
    options: [
      { i18n: 'i18n.prezius.validation.complaints.form.immediateCompliance.options.true', value: 'true' },
      { i18n: 'i18n.prezius.validation.complaints.form.immediateCompliance.options.false', value: 'false' }
    ]
  };
  contestedBatchCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.complaints.form.contestedBatchCount.label' },
    hint: { i18n: '', disabled: true }
  };
  contestedPieceCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.complaints.form.contestedPieceCount.label' },
    hint: { i18n: '', disabled: true }
  };
  complaintControlFeeHoursInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    label: { i18n: 'i18n.prezius.validation.complaints.form.complaintControlFeeHours.label' },
    hint: { i18n: 'i18n.prezius.validation.complaints.form.complaintControlFeeHours.hint' },
    step: 0.25
  };
  descriptionInputConfig: QdFormTextAreaConfiguration = {
    label: { i18n: 'i18n.prezius.validation.complaints.form.description.label' },
    hint: { i18n: 'i18n.prezius.validation.complaints.form.description.hint' },
    rows: 5
  };

  submitForm() {
    let complaintData: ComplaintUpdateDto = {
      immediateCompliance: this.form.get('immediateCompliance')?.value === 'true',
      contestedBatchCount: this.form.get('contestedBatchCount')?.value,
      contestedPieceCount: this.form.get('contestedPieceCount')?.value,
      complaintControlFeeHours: this.form.get('complaintControlFeeHours')?.value,
      description: this.form.get('description')?.value
    };
    this.complaintService.updateComplaint(this.complaint.complaintId, complaintData).subscribe();
    this.closeDialog();
  }

  closeDialog(): void {
    this.dialogRef.close();
  }
}
