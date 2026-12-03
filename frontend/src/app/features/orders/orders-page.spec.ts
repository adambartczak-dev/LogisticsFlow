import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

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

import { AuthService } from '../../core/auth/auth-service';
import { createAuthStub } from '../../core/auth/auth-test-stub';

import { OrdersPage } from './orders-page';
import { SalesOrder } from './sales-order';

describe('OrdersPage', () => {

  let fixture: ComponentFixture<OrdersPage>;
  let component: OrdersPage;
  let http: HttpTestingController;
  let auth: ReturnType<typeof createAuthStub>;

  function fillOrder(): void {

    component.form.patchValue({
      orderNumber: ' SO-TEST-001 ',
      customerName: ' Test Customer ',
      warehouseId: 1
    });

    component.items.at(0).setValue({
      productId: 1,
      quantity: 10
    });

    component.addItem();

    component.items.at(1).setValue({
      productId: 2,
      quantity: 5
    });

  }

  beforeEach(async () => {

    auth = createAuthStub('OPERATOR');

    await TestBed.configureTestingModule({

      imports: [OrdersPage],

      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth }
      ]

    }).compileComponents();

    fixture = TestBed.createComponent(OrdersPage);

    component = fixture.componentInstance;

    http = TestBed.inject(HttpTestingController);

    component.loaded.set(true);

  });

  afterEach(() => http.verify());

  it('should add and remove dynamic order items', () => {

    expect(component.items.length).toBe(1);

    component.addItem();
    component.addItem();

    expect(component.items.length).toBe(3);

    component.removeItem(1);

    expect(component.items.length).toBe(2);

    component.removeItem(0);

    expect(component.items.length).toBe(1);

    component.removeItem(0);

    expect(component.items.length).toBe(1);

  });

  it('should reject an invalid order', () => {

    expect(component.form.invalid).toBe(true);

    component.submit();

    expect(
      component.form.controls.orderNumber.touched
    ).toBe(true);

    http.expectNone('/api/orders');

  });

  it('should reject duplicate products', () => {

    fillOrder();

    component.items.at(1).setValue({
      productId: 1,
      quantity: 5
    });

    component.submit();

    expect(component.session.error()).toBe(
      'Duplicate products are not allowed in an order.'
    );

    http.expectNone('/api/orders');

  });

  it('should create an order and reset the form', () => {

    fillOrder();

    component.submit();

    expect(component.session.busy()).toBe(true);

    const request = http.expectOne('/api/orders');

    expect(request.request.method).toBe('POST');

    expect(request.request.body).toEqual({

      orderNumber: 'SO-TEST-001',
      customerName: 'Test Customer',
      warehouseId: 1,

      items: [
        { productId: 1, quantity: 10 },
        { productId: 2, quantity: 5 }
      ]

    });

    const order: SalesOrder = {

      id: 1,
      orderNumber: 'SO-TEST-001',
      customerName: 'Test Customer',
      warehouseId: 1,
      warehouseCode: 'WH-001',
      status: 'RESERVED',
      createdAt: '2026-12-03T12:00:00Z',
      totalQuantity: 15,

      items: [

        {
          id: 1,
          productId: 1,
          sku: 'TS-001',
          productName: 'Temperature Sensor',
          quantity: 10
        },

        {
          id: 2,
          productId: 2,
          sku: 'EM-001',
          productName: 'Electric Motor',
          quantity: 5
        }

      ]

    };

    request.flush(order, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.session.busy()).toBe(false);
    expect(component.orders()).toEqual([order]);
    expect(component.items.length).toBe(1);

    expect(
      component.form.controls.orderNumber.value
    ).toBe('');

  });

  it('should prevent reader from creating orders', () => {

    fillOrder();

    auth.role.set('READER');

    component.submit();

    fixture.detectChanges();

    expect(component.displayedColumns())
      .not.toContain('actions');

    expect(
      fixture.nativeElement.querySelector('form')
    ).toBeNull();

    http.expectNone('/api/orders');

  });

});