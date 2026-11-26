import { DialogRef } from '@angular/cdk/dialog';
import { QrScanDialogComponent, QrScanDialogResult } from './qr-scan-dialog.component';
import { TestBed } from '@angular/core/testing';
import { QdDialogService, QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { of, throwError } from 'rxjs';
import { MockQdFormBuilder } from '../../test/mock-qd-form-builder';
import { OrderService } from '../../services/order.service';

// ---- Mocks for services ----
class OrderServiceMock {
  fetchOrderIdByBusinessId = jest.fn();
}
class QdDialogServiceMock {
  open = jest.fn();
}

describe('QrScanDialogComponent (class-only, no TestBed)', () => {
  let component: QrScanDialogComponent;
  let dialogRef: DialogRef<QrScanDialogResult>;
  let orderService: OrderServiceMock;
  let dialogService: QdDialogServiceMock;
  beforeEach(() => {
    dialogRef = {
      close: jest.fn()
    } as any;

    orderService = new OrderServiceMock();
    dialogService = new QdDialogServiceMock();

    TestBed.configureTestingModule({
      providers: [
        QrScanDialogComponent,
        {
          provide: QdFormBuilder,
          useValue: new MockQdFormBuilder()
        },
        {
          provide: DialogRef,
          useValue: dialogRef
        },
        {
          provide: OrderService,
          useValue: orderService
        },
        {
          provide: QdDialogService,
          useValue: dialogService
        }
      ]
    });

    component = TestBed.inject(QrScanDialogComponent);
    component.ngOnInit();
  });

  it('initializes form with scannedText control', () => {
    expect(component.form).toBeTruthy();
    expect(component.form.get('scannedText')).toBeTruthy();
    expect(component.form.get('scannedText')?.value).toBeNull();
  });

  describe('qrScanResult()', () => {
    it('returns null observable when scannedText is empty', done => {
      component.form.patchValue({ scannedText: null });
      component.qrScanResult().subscribe(res => {
        expect(res).toBeNull();
        expect(orderService.fetchOrderIdByBusinessId).not.toHaveBeenCalled();
        done();
      });
    });

    it('returns null observable when scannedText has no "/" separator', done => {
      component.form.patchValue({ scannedText: '123456-PMHM-01-123456' }); // missing /pos
      component.qrScanResult().subscribe(res => {
        expect(res).toBeNull();
        expect(orderService.fetchOrderIdByBusinessId).not.toHaveBeenCalled();
        done();
      });
    });

    it('maps valid scannedText to {orderId, positionNumber}', done => {
      // Pattern: 6 digits - PMHM - 0[1-9] - 6 digits / [1-99]
      const businessId = '123456-PMHM-01-654321';
      const positionNumber = '7';
      component.form.patchValue({ scannedText: `${businessId}/${positionNumber}` });

      orderService.fetchOrderIdByBusinessId.mockReturnValue(of('order-abc'));

      component.qrScanResult().subscribe(res => {
        expect(orderService.fetchOrderIdByBusinessId).toHaveBeenCalledWith(businessId);
        expect(res).toEqual<QrScanDialogResult>({
          orderId: 'order-abc',
          positionNumber: '7'
        });
        done();
      });
    });
  });

  describe('submit()', () => {
    it('early-returns when form is invalid', () => {
      // Since we ignore validators in FakeQdFormBuilder, mark form invalid manually:
      component.form.setErrors({ invalid: true });

      const spyQr = jest.spyOn(component, 'qrScanResult');
      component.submit();

      expect(spyQr).not.toHaveBeenCalled();
      expect(dialogRef.close).not.toHaveBeenCalled();
      expect(dialogService.open).not.toHaveBeenCalled();
    });

    it('closes dialog with scan result on success', done => {
      const businessId = '123456-PMHM-03-999999';
      const positionNumber = '12';
      component.form.setErrors(null); // make it valid
      component.form.patchValue({ scannedText: `${businessId}/${positionNumber}` });

      orderService.fetchOrderIdByBusinessId.mockReturnValue(of('order-999'));

      // Wrap in subscribe because submit() subscribes internally
      component.submit();

      // submit() will close synchronously after subscription
      setTimeout(() => {
        expect(dialogRef.close).toHaveBeenCalledWith({
          orderId: 'order-999',
          positionNumber: '12'
        });
        expect(dialogService.open).not.toHaveBeenCalled();
        done();
      }, 0);
    });

    it('opens error dialog when service errors', done => {
      const businessId = '654321-PMHM-05-000123';
      component.form.setErrors(null);
      component.form.patchValue({ scannedText: `${businessId}/1` });

      orderService.fetchOrderIdByBusinessId.mockReturnValue(throwError(() => new Error('boom')));

      component.submit();

      setTimeout(() => {
        expect(dialogService.open).toHaveBeenCalledTimes(1);
        // We don’t assert full config object to avoid coupling; just ensure it’s our InfoDialogComponent and has i18n message/title
        const [cmp, cfg] = dialogService.open.mock.calls[0];
        expect(cmp?.name || cmp).toContain('InfoDialogComponent'); // depending on jest transform, this may be the class or a string
        expect(cfg?.data?.message?.i18n).toBe('i18n.prezius.validation.qrScanDialog.errorDialog.submitError');
        expect(cfg?.title?.i18n).toBe('i18n.prezius.validation.qrScanDialog.errorDialog.submitError');
        // Dialog should NOT have been closed with a result
        expect(dialogRef.close).not.toHaveBeenCalled();
        done();
      }, 0);
    });
  });

  it('cancel() closes with null', () => {
    component.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith(null);
  });
});
