import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { forkJoin, Observable } from 'rxjs';

import {
  InventoryItem,
  InventoryOperationRequest
} from '../inventory/inventory-item';

import {
  SalesOrder,
  CreateOrderRequest
} from '../orders/sales-order';

import {
  Shipment,
  CreateShipmentRequest
} from '../shipments/shipment';

import {
  WarehouseSummary,
  LogisticsReport
} from '../reports/logistics-report';

import {
  WarehouseService
} from '../warehouses/warehouse-service';

import {
  ProductService
} from '../products/product-service';

@Injectable({
  providedIn: 'root'
})
export class OperationsApi {

  private readonly http = inject(HttpClient);

  private readonly warehouseService =
    inject(WarehouseService);

  private readonly productService =
    inject(ProductService);

  getInventory(): Observable<InventoryItem[]> {

    return this.http.get<InventoryItem[]>(
      '/api/inventory'
    );

  }

  receive(
    request: InventoryOperationRequest
  ): Observable<InventoryItem> {

    return this.http.post<InventoryItem>(
      '/api/inventory/receive',
      request
    );

  }

  issue(
    request: InventoryOperationRequest
  ): Observable<InventoryItem> {

    return this.http.post<InventoryItem>(
      '/api/inventory/issue',
      request
    );

  }

  getOrders(): Observable<SalesOrder[]> {

    return this.http.get<SalesOrder[]>(
      '/api/orders'
    );

  }

  createOrder(
    request: CreateOrderRequest
  ): Observable<SalesOrder> {

    return this.http.post<SalesOrder>(
      '/api/orders',
      request
    );

  }

  cancelOrder(
    id: number
  ): Observable<SalesOrder> {

    return this.http.post<SalesOrder>(
      `/api/orders/${id}/cancel`,
      null
    );

  }

  getShipments(): Observable<Shipment[]> {

    return this.http.get<Shipment[]>(
      '/api/shipments'
    );

  }

  createShipment(
    request: CreateShipmentRequest
  ): Observable<Shipment> {

    return this.http.post<Shipment>(
      '/api/shipments',
      request
    );

  }

  refreshShipmentStatus(
    id: number
  ): Observable<Shipment> {

    return this.http.post<Shipment>(
      `/api/shipments/${id}/refresh-status`,
      null
    );

  }

  loadInventoryPage() {

    return forkJoin({

      warehouses:
        this.warehouseService.getWarehouses(),

      products:
        this.productService.getProducts(),

      inventory:
        this.getInventory()

    });

  }

  loadOrdersPage() {

    return forkJoin({

      warehouses:
        this.warehouseService.getWarehouses(),

      products:
        this.productService.getProducts(),

      orders:
        this.getOrders()

    });

  }

  loadShipmentsPage() {

    return forkJoin({

      orders:
        this.getOrders(),

      shipments:
        this.getShipments()

    });

  }

  loadReport(): Observable<LogisticsReport> {

    return forkJoin({

      warehouseSummary:
        this.http.get<WarehouseSummary>(
          '/api/warehouses/summary'
        ),

      warehouses:
        this.warehouseService.getWarehouses(),

      inventory:
        this.getInventory(),

      orders:
        this.getOrders(),

      shipments:
        this.getShipments()

    });

  }

}