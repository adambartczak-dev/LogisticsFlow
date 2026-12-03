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

import { AuthService } from '../../core/auth/auth-service';
import { createAuthStub } from '../../core/auth/auth-test-stub';

import { InventoryPage } from '../inventory/inventory-page';
import { ShipmentsPage } from '../shipments/shipments-page';

describe('Operation permissions', () => {

  let http: HttpTestingController;

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [
        InventoryPage,
        ShipmentsPage
      ],

      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: createAuthStub('READER')
        }
      ]

    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

  });

  afterEach(() => http.verify());

  it('should prevent reader from modifying inventory', () => {

    const fixture = TestBed.createComponent(InventoryPage);

    const component = fixture.componentInstance;

    component.loaded.set(true);

    component.form.setValue({
      warehouseId: 1,
      productId: 1,
      quantity: 10,
      operation: 'receive'
    });

    component.submit();

    fixture.detectChanges();

    expect(component.form.valid).toBe(true);

    expect(
      fixture.nativeElement.querySelector('form')
    ).toBeNull();

    http.expectNone('/api/inventory/receive');

  });

  it('should prevent reader from creating shipments', () => {

    const fixture = TestBed.createComponent(ShipmentsPage);

    const component = fixture.componentInstance;

    component.loaded.set(true);

    component.orders.set([{
      id: 1,
      orderNumber: 'SO-TEST-001',
      customerName: 'Test Customer',
      warehouseId: 1,
      warehouseCode: 'WH-001',
      status: 'RESERVED',
      createdAt: '2026-12-03T12:00:00Z',
      totalQuantity: 10,
      items: []
    }]);

    component.form.setValue({
      orderId: 1,
      deliveryAddress: 'Test address'
    });

    component.submit();

    fixture.detectChanges();

    expect(component.form.valid).toBe(true);
    expect(component.displayedColumns()).not.toContain('actions');

    expect(
      fixture.nativeElement.querySelector('form')
    ).toBeNull();

    http.expectNone('/api/shipments');

  });

});