import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { appEnvironment } from '../../environments/environment';
import { Complaint } from '../models/Complaint';
import { ComplaintUpdateDto } from '../models/ComplaintUpdateDto';

@Injectable({
  providedIn: 'root'
})
export class ComplaintService {
  private httpClient = inject(HttpClient);

  private complaints = new BehaviorSubject<Complaint[]>([]);

  get complaints$() {
    return this.complaints.asObservable();
  }

  fetchComplaints(orderId: string): Observable<Complaint[]> {
    return this.httpClient
      .get<Complaint[]>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderId)}/complaints`)
      .pipe(
        tap(complaints => {
          this.complaints.next(complaints);
        })
      );
  }

  updateComplaint(id: string, complaintData: ComplaintUpdateDto): Observable<Complaint> {
    return this.httpClient
      .put<Complaint>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/complaints/${encodeURIComponent(id)}`, complaintData)
      .pipe(
        tap((updatedComplaint: Complaint): void => {
          this.complaints.next(
            this.complaints.value.map((complaint: Complaint): Complaint => {
              if (complaint.complaintId !== updatedComplaint.complaintId) {
                return complaint;
              }

              return updatedComplaint;
            })
          );
        })
      );
  }
}
