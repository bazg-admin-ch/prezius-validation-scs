// ---- Tiny shim to replace QdFormBuilder in unit tests ----
import { FormControl, FormGroup } from '@angular/forms';

export class MockQdFormBuilder {
  group(cfg: Record<string, any>): FormGroup {
    const controls: Record<string, FormControl> = {};
    Object.entries(cfg).forEach(([key, val]) => {
      if (Array.isArray(val)) {
        controls[key] = new FormControl(val[0]); // ignore validators in unit tests
      } else {
        controls[key] = new FormControl(val);
      }
    });
    return new FormGroup(controls);
  }
}
