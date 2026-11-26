import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { ComplaintService } from './services/complaint.service';
import { Complaint } from './models/Complaint';

@Injectable({
  providedIn: 'root'
})
export class ComplaintResolverService {
  private httpClient = inject(HttpClient);
  private complaintService = inject(ComplaintService);

  resolve(route: ActivatedRouteSnapshot): Observable<Complaint[]> {
    const pathId: string = route.queryParams['order-id'];
    return this.complaintService.fetchComplaints(pathId);
  }
}
