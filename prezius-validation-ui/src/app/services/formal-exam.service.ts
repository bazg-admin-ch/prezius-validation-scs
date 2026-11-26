import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { appEnvironment } from '../../environments/environment';
import { FormalExam } from '../models/FormalExam';
import { FormalExamUpdateDto } from '../models/FormalExamUpdateDto';

@Injectable({
  providedIn: 'root'
})
export class FormalExamService {
  private httpClient = inject(HttpClient);

  private formalExams: BehaviorSubject<FormalExam[]> = new BehaviorSubject<FormalExam[]>([]);

  get formalExams$() {
    return this.formalExams.asObservable();
  }

  fetchFormalExams(orderId: string): Observable<FormalExam[]> {
    return this.httpClient
      .get<FormalExam[]>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderId)}/formalexams`
      )
      .pipe(
        tap((formalExams: FormalExam[]): void => {
          this.formalExams.next(formalExams);
        })
      );
  }

  updateFormalExam(id: string, formalExamData: FormalExamUpdateDto): Observable<FormalExam> {
    return this.httpClient
      .put<FormalExam>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/formalexams/${encodeURIComponent(id)}`,
        formalExamData
      )
      .pipe(
        tap((updatedFormalExam: FormalExam): void => {
          this.formalExams.next(
            this.formalExams.value.map((formalExam: FormalExam): FormalExam => {
              if (formalExam.id !== updatedFormalExam.id) {
                return formalExam;
              }

              return updatedFormalExam;
            })
          );
        })
      );
  }
}
