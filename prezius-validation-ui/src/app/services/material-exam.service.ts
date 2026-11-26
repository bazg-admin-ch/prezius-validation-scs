import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { MaterialExam } from '../models/MaterialExam';
import { appEnvironment } from '../../environments/environment';
import { MaterialExamUpdateDto } from '../models/MaterialExamUpdateDto';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class MaterialExamService {
  private httpClient = inject(HttpClient);

  private materialExams: BehaviorSubject<MaterialExam[]> = new BehaviorSubject<MaterialExam[]>([]);

  get materialExams$() {
    return this.materialExams.asObservable();
  }

  fetchMaterialExams(orderId: string): Observable<MaterialExam[]> {
    return this.httpClient
      .get<MaterialExam[]>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderId)}/materialexams`
      )
      .pipe(
        tap((materialExams: MaterialExam[]): void => {
          this.materialExams.next(materialExams);
        })
      );
  }

  updateMaterialExams(id: string, materialExamData: MaterialExamUpdateDto): Observable<MaterialExam> {
    return this.httpClient
      .put<MaterialExam>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/materialexams/${encodeURIComponent(id)}`,
        materialExamData
      )
      .pipe(
        tap((updatedMaterialExam: MaterialExam): void => {
          this.materialExams.next(
            this.materialExams.value.map((materialExam: MaterialExam): MaterialExam => {
              if (materialExam.id !== updatedMaterialExam.id) {
                return materialExam;
              }

              return updatedMaterialExam;
            })
          );
        })
      );
  }
}
