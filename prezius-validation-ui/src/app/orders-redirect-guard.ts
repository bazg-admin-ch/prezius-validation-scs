import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, RouterStateSnapshot } from '@angular/router';
import { ValidationService } from './services/validation.service';
import { serviceBaseURLs } from '../environments/environment';

export const ordersRedirectGuard: CanActivateFn = (
  route: ActivatedRouteSnapshot,
  state: RouterStateSnapshot
): boolean => {
  const validationService = inject(ValidationService);
  if (validationService.orderId) {
    window.location.href = `${serviceBaseURLs.order}orders/${validationService.orderId}/details`;
  } else {
    window.location.href = `${serviceBaseURLs.order}orders`;
  }
  return true;
};
