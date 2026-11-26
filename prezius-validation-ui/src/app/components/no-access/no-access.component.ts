import { Component } from '@angular/core';
import { QdPageConfig } from '@quadrel-enterprise-ui/framework';

@Component({
  selector: 'app-no-access',
  templateUrl: './no-access.component.html',
  standalone: false
})
export class NoAccessComponent {
  pageConfig: QdPageConfig = {
    title: { i18n: 'i18n.forbidden.noAccess' }
  };
}
