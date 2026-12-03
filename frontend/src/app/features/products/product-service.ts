import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Product,
  CreateProductRequest,
  UpdateProductRequest
} from './product';

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/products';

  getProducts(): Observable<Product[]> {

    return this.http.get<Product[]>(
      this.apiUrl
    );

  }

  createProduct(
    request: CreateProductRequest
  ): Observable<Product> {

    return this.http.post<Product>(
      this.apiUrl,
      request
    );

  }

  updateProduct(
    id: number,
    request: UpdateProductRequest
  ): Observable<Product> {

    return this.http.put<Product>(
      `${this.apiUrl}/${id}`,
      request
    );

  }

}