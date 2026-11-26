import { ActivatedRouteSnapshot, Routes } from '@angular/router';
import { QdApplicationRoleFilter, QdAuthorizationGuard } from '@quadrel-enterprise-ui/auth';
import { ValidationResolverService } from '../../validation-resolver.service';
import { ExamsComponent } from '../../exams/exams.component';
import { FormalExamsResolverService } from '../../formal-exams-resolver.service';
import { MaterialExamsResolverService } from '../../material-exams-resolver.service';
import { ComplaintResolverService } from '../../complaint-resolver.service';
import { NoAccessComponent } from '../../components/no-access/no-access.component';
import { ordersRedirectGuard } from '../../orders-redirect-guard';
import { DummyRedirectComponent } from '../../dummy-redirect.component';
import { LayoutComponent } from '../../components/layout/layout.component';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'views/validations',
    pathMatch: 'full'
  },
  {
    path: 'orders',
    canActivate: [ordersRedirectGuard],
    component: DummyRedirectComponent
  },
  {
    path: 'views',
    component: LayoutComponent,
    canActivate: [QdAuthorizationGuard, (route: ActivatedRouteSnapshot) => !!route.queryParams['order-id']],
    data: {
      roleFilter: [
        [
          QdApplicationRoleFilter.hasRoleForAllPartners({
            system: 'prezius',
            resource: 'formalexam',
            operation: 'read'
          }),
          QdApplicationRoleFilter.hasRoleForAllPartners({
            system: 'prezius',
            resource: 'materialexam',
            operation: 'read'
          }),
          QdApplicationRoleFilter.hasRoleForAllPartners({
            system: 'prezius',
            resource: 'complaint',
            operation: 'read'
          })
        ]
      ]
    },
    children: [
      {
        path: 'validations',
        component: ExamsComponent,
        resolve: {
          validations: ValidationResolverService,
          formalExams: FormalExamsResolverService,
          materialExams: MaterialExamsResolverService,
          complaints: ComplaintResolverService
        },
        canLoad: [QdAuthorizationGuard],
        runGuardsAndResolvers: 'always',
        data: {
          isHome: true,
          pageLevel: 'detail',
          previousHref: 'orders'
        }
      }
    ]
  },
  {
    path: 'Forbidden',
    component: NoAccessComponent
  },
  {
    path: '**',
    redirectTo: 'views/validations'
  }
];
