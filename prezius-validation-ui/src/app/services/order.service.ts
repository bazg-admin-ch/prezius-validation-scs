import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { appEnvironment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly httpClient = inject(HttpClient);

  fetchOrderIdByBusinessId(orderBusinessId: string): Observable<string> {
    return this.httpClient
      .get<OrderIdDto>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderBusinessId)}/id`)
      .pipe(map(orderIdDto => orderIdDto.orderId));
  }
}

interface OrderIdDto {
  orderId: string;
}
