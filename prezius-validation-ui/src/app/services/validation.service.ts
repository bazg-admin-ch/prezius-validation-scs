import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { appEnvironment } from '../../environments/environment';
import { Validation } from '../models/Validation';
import { ValidationUpdateDto } from '../models/ValidationUpdateDto';

@Injectable({
  providedIn: 'root'
})
export class ValidationService {
  private httpClient = inject(HttpClient);

  public orderId = null;

  private validations: BehaviorSubject<Validation[]> = new BehaviorSubject<Validation[]>([]);

  get validations$() {
    return this.validations.asObservable();
  }

  fetchValidationsByOrderId(orderId: string): Observable<Validation[]> {
    return this.httpClient
      .get<Validation[]>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderId)}/validations`
      )
      .pipe(
        tap((validations: Validation[]): void => {
          this.validations.next(validations);
        })
      );
  }

  updateValidations(id: string, validationData: ValidationUpdateDto): Observable<Validation> {
    return this.httpClient
      .put<Validation>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/validations/${encodeURIComponent(id)}`,
        validationData
      )
      .pipe(
        tap((updatedValidation: Validation): void => {
          this.validations.next(
            this.validations.value.map((validation: Validation): Validation => {
              if (validation.id !== updatedValidation.id) {
                return validation;
              }

              return updatedValidation;
            })
          );
        })
      );
  }
}
