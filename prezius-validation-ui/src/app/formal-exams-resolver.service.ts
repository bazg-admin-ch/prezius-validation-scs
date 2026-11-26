import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { FormalExam } from './models/FormalExam';
import { FormalExamService } from './services/formal-exam.service';

@Injectable({
  providedIn: 'root'
})
export class FormalExamsResolverService {
  private formalExamService = inject(FormalExamService);

  resolve(route: ActivatedRouteSnapshot): Observable<FormalExam[]> {
    const orderId = route.queryParams['order-id'];
    return this.formalExamService.fetchFormalExams(orderId);
  }
}
