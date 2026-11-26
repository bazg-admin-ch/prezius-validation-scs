import { Component, OnInit, inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { QdAuthConfigFull, QdAuthenticationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import {
  QdDialogAuthSessionEndService,
  QdShellConfig,
  QdShellServiceNavigationEnvironment,
  QdShellNavigationConfig
} from '@quadrel-enterprise-ui/framework';
import { combineLatestWith, map, Observable, startWith } from 'rxjs';
import { ServiceUrlsResponseDto, ServiceURLsUIAPIService } from './modules/openapi';
import { FeatureFlags } from './enums/FeatureFlags';
import { AppState } from './shared/store/reducers/app.reducer';
import { featureFlagsSelector } from './shared/store/selectors/feature-flags.selector';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  standalone: false
})
export class AppComponent implements OnInit {
  private readonly sessionEndService = inject(QdDialogAuthSessionEndService);
  private readonly authenticationService = inject(QdAuthenticationService);
  private readonly configService = inject(QdConfigService);
  private readonly serviceUrlsService = inject(ServiceURLsUIAPIService);
  private readonly store = inject<Store<AppState>>(Store);

  shellConfig$: Observable<QdShellConfig>;

  ngOnInit(): void {
    this.setShellConfig();
    this.authenticationService.registerBeforeSessionLogoutHandler(this.sessionEndService.getLogoutHandler());
  }

  private setShellConfig(): void {
    this.shellConfig$ = this.authenticationService.getClaims().pipe(
      startWith(null),
      combineLatestWith(this.configService.config$, this.store.select(featureFlagsSelector)),
      map(([claims, config, featureFlags]: [QdClaims | null, QdAuthConfigFull, FeatureFlags]): QdShellConfig => {
        return {
          title: { i18n: 'i18n.application.title' },
          isInternal: false,
          headerWidget: {
            isDisabled: true
          },
          serviceNavigation: {
            languageList: ['de', 'fr', 'it', 'en'],
            isInfoActive: false,
            showLanguages: true,
            showNotifications: true,
            showEportalServices: true,
            showProfile: true,
            pamsEnvironment: config.pamsEnvironment as QdShellServiceNavigationEnvironment,
            pamsAppId: 'APP05778'
          },
          navigation: featureFlags.PREZIUS_3_0
            ? this.createNavigation(claims?.bproles ?? {}, claims?.userroles ?? [])
            : undefined,
          isFooterSticky: true,
          copyrightInfo: {
            i18n: 'i18n.application.organization.name',
            showYear: true
          }
        };
      })
    );
  }

  private createNavigation(bpRoles: { [bpId: string]: string[] }, userroles: string[]): QdShellNavigationConfig[] {
    const isGP = Object.keys(bpRoles).length > 0;
    const isEMK = userroles.length > 0;
    const allRoles = [...userroles, ...Object.values(bpRoles).flat()];
    const hasRole = (role: string): boolean => allRoles.some(r => r.includes(role));

    const entries: Array<[boolean, QdShellNavigationConfig]> = [
      [
        true,
        {
          i18n: 'i18n.navigation.preziusInfo',
          icon: 'circleInfo',
          handler: this.serviceUrlHandler('preziusRegisterServiceBaseUrl')
        }
      ],
      [
        hasRole('marklicence-application') || hasRole('agreement-application') || hasRole('application'),
        {
          i18n: 'i18n.navigation.application',
          icon: 'licenseDraft',
          handler: this.serviceUrlHandler('preziusApplicationServiceBaseUrl')
        }
      ],
      [
        isEMK && hasRole('bpmatching'),
        {
          i18n: 'i18n.navigation.matchmaking',
          icon: 'circleArrow',
          handler: this.serviceUrlHandler('preziusMatchmakingServiceBaseUrl')
        }
      ],
      [
        (isGP || isEMK) && hasRole('billing'),
        {
          i18n: 'i18n.navigation.invoices',
          icon: 'fileText',
          handler: this.serviceUrlHandler('preziusBillingServiceBaseUrl')
        }
      ],
      [
        isEMK && hasRole('reporting'),
        {
          i18n: 'i18n.navigation.reporting',
          icon: 'analytics',
          handler: this.serviceUrlHandler('preziusReportingServiceBaseUrl')
        }
      ],
      [
        (isGP || isEMK) && hasRole('order'),
        { i18n: 'i18n.navigation.orders', icon: 'cube', handler: this.serviceUrlHandler('preziusOrderServiceBaseUrl') }
      ],
      [
        isEMK && hasRole('analysis'),
        {
          i18n: 'i18n.navigation.protocols',
          icon: 'task',
          handler: this.serviceUrlHandler('preziusAnalysisServiceBaseUrl')
        }
      ],
      [
        hasRole('auditcase'),
        {
          i18n: 'i18n.navigation.audit',
          icon: 'eye',
          handler: this.serviceUrlHandler('preziusAuditServiceBaseUrl')
        }
      ]
    ];

    return entries.filter(([visible]) => visible).map(([, item]) => item);
  }

  private serviceUrlHandler(urlKey: keyof ServiceUrlsResponseDto): () => void {
    return (): void => {
      this.serviceUrlsService.getServiceUrls().subscribe(urls => (window.location.href = urls[urlKey]));
    };
  }
}
