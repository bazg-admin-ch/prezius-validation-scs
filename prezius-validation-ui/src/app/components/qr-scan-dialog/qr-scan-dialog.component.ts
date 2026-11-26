import { Component, OnInit, inject } from '@angular/core';
import {
  QdDialogConfig,
  QdFormInputConfiguration,
  QdDialogService,
  QdDialogSize,
  QdFormBuilder,
  QdFormGroup,
  QdValidators
} from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { map, Observable, of } from 'rxjs';
import { OrderService } from '../../services/order.service';
import { InfoDialogComponent } from '../info-dialog/info-dialog.component';

const ORDER_BUSINESS_ID_PATTERN = /^\d{6}-PMHM-0[1-9]-\d{6}\/[1-9]\d?$/;

@Component({
  selector: 'app-qr-scan-dialog',
  templateUrl: './qr-scan-dialog.component.html',
  styleUrls: ['./qr-scan-dialog.component.scss'],
  standalone: false
})
export class QrScanDialogComponent implements OnInit {
  private readonly dialogRef = inject<DialogRef<QrScanDialogResult>>(DialogRef);
  private readonly orderService = inject(OrderService);
  private readonly fb = inject(QdFormBuilder);
  private readonly dialogService = inject(QdDialogService);

  form: QdFormGroup;
  scanInputConfig: QdFormInputConfiguration = {
    inputType: 'text',
    hasAutofocus: true,
    label: { i18n: 'i18n.prezius.validation.qrScanDialog.scannedText.label' },
    hint: { i18n: 'i18n.prezius.validation.qrScanDialog.scannedText.hint' }
  };

  qrScanResult(): Observable<QrScanDialogResult> {
    const scannedText = this.form.get('scannedText')?.value;
    if (!scannedText) {
      return of(null);
    }
    const [orderBusinessId, positionNumber] = scannedText.split('/');
    if (!orderBusinessId || !positionNumber) {
      return of(null);
    }

    return this.orderService.fetchOrderIdByBusinessId(orderBusinessId).pipe(
      map(orderId => {
        return {
          orderId: orderId,
          positionNumber: positionNumber
        };
      })
    );
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      scannedText: [null, [QdValidators.pattern(ORDER_BUSINESS_ID_PATTERN), QdValidators.required()]]
    });
  }

  cancel(): void {
    this.dialogRef.close(null);
  }

  submit(): void {
    if (!this.form.valid) {
      return;
    }
    this.qrScanResult().subscribe(
      (scanResult: QrScanDialogResult) => this.dialogRef.close(scanResult),
      () => this.openSubmitErrorDialog()
    );
  }

  private openSubmitErrorDialog(): void {
    const dialogPayload: QdDialogConfig = {
      data: {
        message: {
          i18n: 'i18n.prezius.validation.qrScanDialog.errorDialog.submitError'
        }
      },
      dialogSize: QdDialogSize.Default,
      title: {
        i18n: 'i18n.prezius.validation.qrScanDialog.errorDialog.submitError'
      }
    };
    this.dialogService.open(InfoDialogComponent, dialogPayload);
  }
}

export interface QrScanDialogResult {
  orderId: string;
  positionNumber: string;
}
