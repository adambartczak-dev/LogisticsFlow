import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import { Warehouse } from './warehouse';

import {
  CreateWarehouseRequest
} from './create-warehouse-request';

@Injectable({
  providedIn: 'root'
})
export class WarehouseService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/warehouses';

  getWarehouses(): Observable<Warehouse[]> {

    return this.http.get<Warehouse[]>(
      this.apiUrl
    );

  }

  createWarehouse(
    request: CreateWarehouseRequest
  ): Observable<Warehouse> {

    return this.http.post<Warehouse>(
      this.apiUrl,
      request
    );

  }

}