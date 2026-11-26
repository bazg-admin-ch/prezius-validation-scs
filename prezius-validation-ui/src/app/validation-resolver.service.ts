import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { Observable } from 'rxjs';
import { ValidationService } from './services/validation.service';
import { Validation } from './models/Validation';

@Injectable({
  providedIn: 'root'
})
export class ValidationResolverService implements Resolve<Validation[]> {
  private validationService = inject(ValidationService);

  resolve(route: ActivatedRouteSnapshot): Observable<Validation[]> {
    const orderId = route.queryParams['order-id'];
    this.validationService.orderId = orderId;
    return this.validationService.fetchValidationsByOrderId(orderId);
  }
}
