import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { appEnvironment } from '../environments/environment';
import { FeatureFlags } from './enums/FeatureFlags';

@Injectable({
  providedIn: 'root'
})
export class FeatureFlagsService {
  private readonly _http = inject(HttpClient);

  getFeatureFlags(): Observable<FeatureFlags> {
    return this._http.get<FeatureFlags>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/features`);
  }
}
