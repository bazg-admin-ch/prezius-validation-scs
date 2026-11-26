import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { MaterialExam } from './models/MaterialExam';
import { MaterialExamService } from './services/material-exam.service';

@Injectable({
  providedIn: 'root'
})
export class MaterialExamsResolverService {
  private materialExamService = inject(MaterialExamService);

  resolve(route: ActivatedRouteSnapshot): Observable<MaterialExam[]> {
    const orderId = route.queryParams['order-id'];
    return this.materialExamService.fetchMaterialExams(orderId);
  }
}
