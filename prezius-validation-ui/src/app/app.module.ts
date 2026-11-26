import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { ReactiveFormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { TranslateModule } from '@ngx-translate/core';
import {
  LANGUAGE_ENVIRONMENT,
  qdLanguageLoader,
  WEBLATE_RESOURCES,
  WeblateTranslationResource
} from '@quadrel-enterprise-ui/language';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { APP_ENVIRONMENT, QdUiModule } from '@quadrel-enterprise-ui/framework';

import {
  appEnvironment,
  appSetup,
  authConfig,
  backendServiceEndpointWithoutTrailingSlash
} from '../environments/environment';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { EffectsModule } from '@ngrx/effects';
import { StoreModule } from '@ngrx/store';
import { StoreDevtoolsModule } from '@ngrx/store-devtools';
import { ExamsComponent } from './exams/exams.component';
import { FormalExamFormComponent } from './components/formal-exam-form/formal-exam-form.component';
import { MaterialExamFormComponent } from './components/material-exam-form/material-exam-form.component';
import { ValidationFormComponent } from './components/validation-form/validation-form.component';
import { ComplaintFormComponent } from './components/complaint-form/complaint-form.component';
import { QrScanDialogComponent } from './components/qr-scan-dialog/qr-scan-dialog.component';
import { NoAccessComponent } from './components/no-access/no-access.component';
import { InfoDialogComponent } from './components/info-dialog/info-dialog.component';
import { FeatureFlagEffect } from './shared/store/effects/feature-flag.effect';
import { featureFlagsReducer } from './shared/store/reducers/feature-flags.reducer';
import { LayoutComponent } from './components/layout/layout.component';
import { BASE_PATH } from './modules/openapi';

const appTranslationResource: WeblateTranslationResource = {
  project: 'quadrel',
  component: 'sandbox'
};

@NgModule({
  declarations: [
    AppComponent,
    LayoutComponent,
    ExamsComponent,
    FormalExamFormComponent,
    MaterialExamFormComponent,
    ValidationFormComponent,
    ComplaintFormComponent,
    QrScanDialogComponent,
    NoAccessComponent,
    InfoDialogComponent
  ],
  bootstrap: [AppComponent],
  imports: [
    BrowserModule,
    AppRoutingModule,
    NoopAnimationsModule,
    ReactiveFormsModule,
    StoreModule.forRoot({
      featureFlags: featureFlagsReducer
    }),
    EffectsModule.forRoot([FeatureFlagEffect]),
    StoreDevtoolsModule.instrument({
      name: 'QdAuthSandbox',
      logOnly: appSetup.production,
      connectInZone: true
    }),
    QdUiModule.forRoot(appEnvironment),
    QdAuthModule.forRoot(appSetup, authConfig),
    TranslateModule.forRoot(qdLanguageLoader())
  ],
  providers: [
    {
      provide: WEBLATE_RESOURCES,
      useValue: [appTranslationResource]
    },
    {
      provide: APP_ENVIRONMENT,
      useValue: appEnvironment
    },
    {
      provide: LANGUAGE_ENVIRONMENT,
      useValue: appEnvironment
    },
    {
      provide: BASE_PATH,
      useValue: backendServiceEndpointWithoutTrailingSlash
    },
    provideHttpClient(withInterceptorsFromDi())
  ]
})
export class AppModule {}
