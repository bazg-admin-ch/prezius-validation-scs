import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TranslateModule } from '@ngx-translate/core';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { of, take } from 'rxjs';
import { AppComponent } from './app.component';
import { QdAuthConfigFull, QdAuthenticationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { QdDialogAuthSessionEndService, QdShellConfig } from '@quadrel-enterprise-ui/framework';
import { Router } from '@angular/router';
import { ServiceUrlsResponseDto, ServiceURLsUIAPIService } from './modules/openapi';
import { FeatureFlags } from './enums/FeatureFlags';
import { AppState } from './shared/store/reducers/app.reducer';

describe('AppComponent', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: { readonly registerBeforeSessionLogoutHandler: jest.Mock; readonly getClaims: jest.Mock };
  let mockStore: MockStore<AppState>;

  const buildFeatureFlags = (overrides: Partial<FeatureFlags> = {}): FeatureFlags => ({
    PREZIUS_3_0: true,
    ...overrides
  });

  const buildClaims = (overrides: Partial<QdClaims> = {}): QdClaims =>
    ({
      userroles: [],
      bproles: {},
      ...overrides
    }) as QdClaims;

  const buildServiceUrls = (): ServiceUrlsResponseDto =>
    ({
      preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
      preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
      preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/',
      preziusApplicationServiceBaseUrl: 'http://localhost:4297/prezius-application/',
      preziusRegisterServiceBaseUrl: 'http://localhost:4290/prezius-register/',
      preziusMatchmakingServiceBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
      preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
      preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/'
    }) as ServiceUrlsResponseDto;

  const configureClaims = (claims: QdClaims): void => {
    authenticationService.getClaims.mockReturnValue(of(claims));
  };

  const configureFeatureFlags = (featureFlags: FeatureFlags): void => {
    mockStore.setState({ featureFlags });
  };

  const initializeComponent = (): void => {
    component.ngOnInit();
  };

  const subscribeToShellConfig = (done: jest.DoneCallback, assertion: (config: QdShellConfig) => void): void => {
    component.shellConfig$.pipe(take(1)).subscribe((config: QdShellConfig): void => {
      assertion(config);
      done();
    });
  };

  beforeEach(async (): Promise<void> => {
    authenticationService = {
      registerBeforeSessionLogoutHandler: jest.fn(),
      getClaims: jest.fn().mockReturnValue(of(buildClaims()))
    };

    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        {
          provide: QdDialogAuthSessionEndService,
          useValue: {
            getLogoutHandler: jest.fn().mockReturnValue(() => undefined)
          }
        },
        {
          provide: QdAuthenticationService,
          useValue: authenticationService
        },
        {
          provide: ServiceURLsUIAPIService,
          useValue: {
            getServiceUrls: jest.fn().mockReturnValue(of(buildServiceUrls()))
          }
        },
        {
          provide: QdConfigService,
          useValue: {
            config$: of({
              pamsEnvironment: 'PROD',
              applicationUrl: 'http://localhost:4201',
              mockPams: false
            } as QdAuthConfigFull)
          }
        },
        {
          provide: Router,
          useValue: {
            navigate: jest.fn().mockReturnValue(Promise.resolve(true))
          }
        },
        provideMockStore<AppState>({
          initialState: {
            featureFlags: buildFeatureFlags()
          }
        })
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    mockStore = TestBed.inject(MockStore);
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
  });

  it('should create the app', (): void => {
    expect(component).toBeTruthy();
  });

  it('should show always Prezius Info', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims());
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation).toHaveLength(1);
      expect(config.navigation[0].i18n).toBe('i18n.navigation.preziusInfo');
      expect(config.navigation[0].icon).toBe('circleInfo');
    });
  });

  it('should show Application for EMK with prezius_@marklicence-application_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@marklicence-application_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const appItem = config.navigation.find(n => n.i18n === 'i18n.navigation.application');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('licenseDraft');
    });
  });

  it('should show Application for EMK with prezius_@agreement-application_#read role (OR condition)', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@agreement-application_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation.some(n => n.i18n === 'i18n.navigation.application')).toBeTruthy();
    });
  });

  it('should show Application for GP with prezius_@application_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@application_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const appItem = config.navigation.find(n => n.i18n === 'i18n.navigation.application');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('licenseDraft');
    });
  });

  it('should show Matchmaking only for EMK with prezius_@bpmatching_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@bpmatching_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const matchItem = config.navigation.find(n => n.i18n === 'i18n.navigation.matchmaking');
      expect(matchItem).toBeTruthy();
      expect(matchItem?.icon).toBe('circleArrow');
    });
  });

  it('should not show Matchmaking for GP-only (no userroles)', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@bpmatching_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation.some(n => n.i18n === 'i18n.navigation.matchmaking')).toBeFalsy();
    });
  });

  it('should show Invoices for GP with prezius_@billing_#read role in bproles', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@billing_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const invoiceItem = config.navigation.find(n => n.i18n === 'i18n.navigation.invoices');
      expect(invoiceItem).toBeTruthy();
      expect(invoiceItem?.icon).toBe('fileText');
    });
  });

  it('should show Reporting only for EMK with prezius_@reporting_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@reporting_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const reportingItem = config.navigation.find(n => n.i18n === 'i18n.navigation.reporting');
      expect(reportingItem).toBeTruthy();
      expect(reportingItem?.icon).toBe('analytics');
    });
  });

  it('should not show Reporting for GP-only', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@reporting_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation.some(n => n.i18n === 'i18n.navigation.reporting')).toBeFalsy();
    });
  });

  it('should show Orders for GP with prezius_@order_#read role in bproles', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@order_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const ordersItem = config.navigation.find(n => n.i18n === 'i18n.navigation.orders');
      expect(ordersItem).toBeTruthy();
      expect(ordersItem?.icon).toBe('cube');
    });
  });

  it('should show Order for EMK with prezius_@order_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@order_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const orderItem = config.navigation.find(n => n.i18n === 'i18n.navigation.orders');
      expect(orderItem).toBeTruthy();
      expect(orderItem?.icon).toBe('cube');
    });
  });

  it('should show Analysis only for EMK with prezius_@analysis_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@analysis_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const protocolsItem = config.navigation.find(n => n.i18n === 'i18n.navigation.protocols');
      expect(protocolsItem).toBeTruthy();
      expect(protocolsItem?.icon).toBe('task');
    });
  });

  it('should show Audit for EMK with prezius_@auditcase_#read role', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@auditcase_#read'] }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      const auditItem = config.navigation.find(n => n.i18n === 'i18n.navigation.audit');
      expect(auditItem).toBeTruthy();
      expect(auditItem?.icon).toBe('eye');
    });
  });

  it('should not show Analysis for GP-only', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ bproles: { bp1: ['prezius_@analysis_#read'] } }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation.some(n => n.i18n === 'i18n.navigation.protocols')).toBeFalsy();
    });
  });

  it('should show all 8 items for EMK with all roles present', (done: jest.DoneCallback): void => {
    configureClaims(
      buildClaims({
        userroles: [
          'prezius_@marklicence-application_#read',
          'prezius_@bpmatching_#read',
          'prezius_@billing_#read',
          'prezius_@reporting_#read',
          'prezius_@order_#read',
          'prezius_@analysis_#read',
          'prezius_@auditcase_#read'
        ]
      })
    );

    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config.navigation).toHaveLength(8);

      let capturedHref = '';
      Object.defineProperty(window, 'location', {
        configurable: true,
        value: {
          set href(url: string) {
            capturedHref = url;
          }
        }
      });

      const expectedNavigation = [
        { i18n: 'i18n.navigation.preziusInfo', icon: 'circleInfo', url: 'http://localhost:4290/prezius-register/' },
        {
          i18n: 'i18n.navigation.application',
          icon: 'licenseDraft',
          url: 'http://localhost:4297/prezius-application/'
        },
        { i18n: 'i18n.navigation.matchmaking', icon: 'circleArrow', url: 'http://localhost:4221/prezius-matchmaking/' },
        { i18n: 'i18n.navigation.invoices', icon: 'fileText', url: 'http://localhost:4203/prezius-billing/' },
        { i18n: 'i18n.navigation.reporting', icon: 'analytics', url: 'http://localhost:4206/prezius-reporting/' },
        { i18n: 'i18n.navigation.orders', icon: 'cube', url: 'http://localhost:4200/prezius-order/' },
        { i18n: 'i18n.navigation.protocols', icon: 'task', url: 'http://localhost:4269/prezius-analysis/' },
        { i18n: 'i18n.navigation.audit', icon: 'eye', url: 'http://localhost:4265/prezius-audit/' }
      ];

      expectedNavigation.forEach((expected, index): void => {
        const actual = config.navigation[index];
        expect(actual.i18n).toBe(expected.i18n);
        expect(actual.icon).toBe(expected.icon);
        actual.handler();
        expect(capturedHref).toBe(expected.url);
      });
    });
  });

  it('should generate the shellConfig without navigation when PREZIUS_3_0 is false', (done: jest.DoneCallback): void => {
    configureClaims(buildClaims({ userroles: ['prezius_@validation_#read'] }));
    configureFeatureFlags(buildFeatureFlags({ PREZIUS_3_0: false }));
    initializeComponent();
    subscribeToShellConfig(done, (config: QdShellConfig): void => {
      expect(config).toBeTruthy();
      expect(config.navigation).toBeFalsy();
    });
  });
});
