import { Component, inject } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';

@Component({
  selector: 'app-info-dialog',
  templateUrl: './info-dialog.component.html',
  styleUrls: ['./info-dialog.component.scss'],
  standalone: false
})
export class InfoDialogComponent {
  private dialogRef = inject<DialogRef<void>>(DialogRef);

  readonly dialogData: InfoDialogInputData = this.dialogRef.config.data;

  close() {
    this.dialogRef.close();
  }
}

export interface InfoDialogInputData {
  message: {
    i18n: string;
  };
}
