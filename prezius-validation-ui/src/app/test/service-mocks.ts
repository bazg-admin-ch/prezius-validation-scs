import { of } from 'rxjs';
import { DialogRef } from '@angular/cdk/dialog';
import { QdAuthenticationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { QdDialogAuthSessionEndService } from '@quadrel-enterprise-ui/framework';
import { Router } from '@angular/router';
import { ServiceUrlsResponseDto, ServiceURLsUIAPIService } from '../modules/openapi';

export const mockDialogRef: Partial<DialogRef<string>> = {
  closed: of('some-result')
};

export const fakeAuthSupportService: Partial<QdDialogAuthSessionEndService> = {
  getLogoutHandler: jest.fn().mockReturnValue(() => {})
};

export const fakeAuthenticationService: Partial<QdAuthenticationService> = {
  registerBeforeSessionLogoutHandler: jest.fn(),
  getClaims: jest.fn().mockReturnValue(of({ userroles: [], bproles: {} } as QdClaims))
};

export const fakeConfigService: Partial<QdConfigService> = {
  config$: of({
    pamsEnvironment: 'PROD',
    applicationUrl: 'http://localhost:4201',
    mockPams: false
  } as any)
};

export const fakeServiceUrlService: Partial<ServiceURLsUIAPIService> = {
  getServiceUrls: jest.fn().mockReturnValue(
    of({
      preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
      preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
      preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/',
      preziusApplicationServiceBaseUrl: 'http://localhost:4297/prezius-application/',
      preziusRegisterServiceBaseUrl: 'http://localhost:4290/prezius-register/',
      preziusMatchmakingServiceBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
      preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
      preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/'
    } as ServiceUrlsResponseDto)
  )
};

export const mockRouter: Partial<Router> = {
  navigate: jest.fn().mockReturnValue(Promise.resolve(true))
};
