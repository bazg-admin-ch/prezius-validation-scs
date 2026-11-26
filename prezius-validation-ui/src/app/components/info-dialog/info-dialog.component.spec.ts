import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { Observable, of } from 'rxjs';
import { InfoDialogComponent } from './info-dialog.component';

class FakeTranslateLoader implements TranslateLoader {
  getTranslation(): Observable<Record<string, string>> {
    return of({});
  }
}
describe('InfoDialogComponent', () => {
  let component: InfoDialogComponent;
  let fixture: ComponentFixture<InfoDialogComponent>;
  let mockDialogRef: Partial<jest.Mocked<DialogRef<void>>>;

  beforeEach(async () => {
    mockDialogRef = {
      config: {
        data: {
          message: { i18n: 'translate.key' }
        }
      },
      close: jest.fn()
    };

    await TestBed.configureTestingModule({
      declarations: [InfoDialogComponent],
      imports: [
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader }
        })
      ],
      providers: [{ provide: DialogRef, useValue: mockDialogRef }],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    fixture = TestBed.createComponent(InfoDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('exposes dialogData from dialogRef.config.data', () => {
    expect(component.dialogData).toEqual({ message: { i18n: 'translate.key' } });
  });

  it('renders the translated message in the DOM', () => {
    const text = (fixture.nativeElement as HTMLElement).textContent || '';
    // TranslateFakeLoader returns the key itself
    expect(text).toContain('translate.key');
  });

  it('clicking the OK button calls dialogRef.close()', () => {
    const btn: HTMLButtonElement = fixture.nativeElement.querySelector('[data-test-id="e2e-btn-info-dialog-ok"]');
    expect(btn).toBeTruthy();

    btn.click();
    expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
    expect(mockDialogRef.close).toHaveBeenCalledWith();
  });

  it('close() method calls dialogRef.close()', () => {
    component.close();
    expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
  });
});
