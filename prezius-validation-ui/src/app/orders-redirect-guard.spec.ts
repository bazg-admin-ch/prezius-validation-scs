// ngDevMode must be defined before any Angular imports are loaded
(global as any).ngDevMode = false;

import { serviceBaseURLs } from '../environments/environment';

jest.mock('./services/validation.service', () => ({
  ValidationService: class MockValidationService {
    orderId: string | null = null;
  }
}));

jest.mock('@angular/core', () => {
  const actual = jest.requireActual('@angular/core');
  return {
    ...actual,
    inject: jest.fn()
  };
});

import { inject } from '@angular/core';
import { ordersRedirectGuard } from './orders-redirect-guard';

describe('ordersRedirectGuard', () => {
  let mockValidationService: { orderId: string | null };
  const mockInject = inject as jest.Mock;

  beforeEach(() => {
    mockValidationService = { orderId: null };
    mockInject.mockReturnValue(mockValidationService);
    delete (window as any).location;
    (window as any).location = { href: '' };
  });

  it('redirects to orders list when orderId is null', () => {
    mockValidationService.orderId = null;
    const result = ordersRedirectGuard({} as any, {} as any);
    expect((window as any).location.href).toBe(`${serviceBaseURLs.order}orders`);
    expect(result).toBe(true);
  });

  it('redirects to order details when orderId is set', () => {
    mockValidationService.orderId = 'ORDER-123';
    const result = ordersRedirectGuard({} as any, {} as any);
    expect((window as any).location.href).toBe(`${serviceBaseURLs.order}orders/ORDER-123/details`);
    expect(result).toBe(true);
  });
});
