import { TestBed } from '@angular/core/testing';

import { provideHttpClient } from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { OperationsApi } from './operations-api';
import { LogisticsReport } from '../reports/logistics-report';

describe('OperationsApi', () => {

  let api: OperationsApi;
  let http: HttpTestingController;

  const inventoryRequest = {
    warehouseId: 1,
    productId: 2,
    quantity: 20
  };

  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    api = TestBed.inject(OperationsApi);

    http = TestBed.inject(HttpTestingController);

  });

  afterEach(() => http.verify());

  it('should load all inventory page data in parallel', () => {

    let result: unknown;

    api.loadInventoryPage().subscribe(data => result = data);

    const warehouses = http.expectOne('/api/warehouses');
    const products = http.expectOne('/api/products');
    const inventory = http.expectOne('/api/inventory');

    warehouses.flush([]);
    products.flush([]);

    expect(result).toBeUndefined();

    inventory.flush([]);

    expect(result).toEqual({
      warehouses: [],
      products: [],
      inventory: []
    });

  });

  it.each(['receive', 'issue'] as const)(
    'should perform inventory %s operation',
    operation => {

      api[operation](inventoryRequest).subscribe();

      const request =
        http.expectOne(`/api/inventory/${operation}`);

      expect(request.request.method).toBe('POST');

      expect(request.request.body).toEqual(inventoryRequest);

      request.flush({
        id: 1,
        warehouseId: 1,
        warehouseCode: 'WH-001',
        productId: 2,
        sku: 'EM-001',
        productName: 'Electric Motor',
        stock: 120,
        reserved: 20,
        availableQuantity: 100
      });

    }
  );

  it('should create an order with multiple items', () => {

    const body = {
      orderNumber: 'SO-TEST-001',
      customerName: 'Test Customer',
      warehouseId: 1,
      items: [
        { productId: 1, quantity: 10 },
        { productId: 2, quantity: 5 }
      ]
    };

    api.createOrder(body).subscribe();

    const request = http.expectOne('/api/orders');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(body);

    request.flush(
      { id: 1, status: 'RESERVED' },
      { status: 201, statusText: 'Created' }
    );

  });

  it('should cancel an existing order', () => {

    api.cancelOrder(7).subscribe();

    const request = http.expectOne('/api/orders/7/cancel');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();

    request.flush({
      id: 7,
      status: 'CANCELLED'
    });

  });

  it('should create a shipment', () => {

    const body = {
      orderId: 7,
      deliveryAddress: 'Test address'
    };

    api.createShipment(body).subscribe();

    const request = http.expectOne('/api/shipments');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(body);

    request.flush(
      { id: 1, status: 'DISPATCHED' },
      { status: 201, statusText: 'Created' }
    );

  });

  it('should refresh a shipment status', () => {

    api.refreshShipmentStatus(8).subscribe();

    const request =
      http.expectOne('/api/shipments/8/refresh-status');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();

    request.flush({
      id: 8,
      status: 'IN_TRANSIT'
    });

  });

  it('should combine all report responses', () => {

    let result: LogisticsReport | undefined;

    api.loadReport().subscribe(data => result = data);

    const summary = http.expectOne('/api/warehouses/summary');

    const warehouses = http.expectOne('/api/warehouses');
    const inventory = http.expectOne('/api/inventory');
    const orders = http.expectOne('/api/orders');
    const shipments = http.expectOne('/api/shipments');

    summary.flush({
      warehouseCount: 3,
      totalCapacity: 2250
    });

    warehouses.flush([]);
    inventory.flush([]);
    orders.flush([]);

    expect(result).toBeUndefined();

    shipments.flush([]);

    expect(result?.warehouseSummary).toEqual({
      warehouseCount: 3,
      totalCapacity: 2250
    });

    expect(result?.shipments).toEqual([]);

  });

});