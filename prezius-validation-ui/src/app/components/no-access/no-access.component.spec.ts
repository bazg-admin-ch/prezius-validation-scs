import { NoAccessComponent } from './no-access.component';

describe('NoAccessComponent (class-only)', (): void => {
  let component: NoAccessComponent;

  beforeEach((): void => {
    component = new NoAccessComponent();
  });

  it('pageConfig title is correct', (): void => {
    expect(component.pageConfig.title.i18n).toBe('i18n.forbidden.noAccess');
  });
});
