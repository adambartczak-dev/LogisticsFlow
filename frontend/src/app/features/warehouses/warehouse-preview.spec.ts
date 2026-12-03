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

import { WarehousePreview } from './warehouse-preview';
import { Warehouse } from './warehouse';

describe('WarehousePreview', () => {

  let fixture: ComponentFixture<WarehousePreview>;
  let component: WarehousePreview;
  let http: HttpTestingController;

  const sampleWarehouses: Warehouse[] = [

    {
      id: 2,
      code: 'WH-002',
      name: 'Warsaw Warehouse',
      capacity: 1000
    },

    {
      id: 1,
      code: 'WH-001',
      name: 'Poznan Warehouse',
      capacity: 500
    }

  ];

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [WarehousePreview],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(WarehousePreview);

    component = fixture.componentInstance;

    http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();

  });

  afterEach(() => http.verify());

  it('should not load warehouses automatically', () => {

    expect(component.loading()).toBe(false);
    expect(component.hasLoaded()).toBe(false);
    expect(component.warehouseCount()).toBe(0);

    http.expectNone('/api/warehouses');

  });

  it('should load and sort warehouses', () => {

    component.loadWarehouses();

    expect(component.loading()).toBe(true);

    const request = http.expectOne('/api/warehouses');

    expect(request.request.method).toBe('GET');

    request.flush(sampleWarehouses);

    expect(component.loading()).toBe(false);
    expect(component.hasLoaded()).toBe(true);
    expect(component.error()).toBeNull();

    expect(
      component.warehouses().map(warehouse => warehouse.code)
    ).toEqual(['WH-001', 'WH-002']);

    expect(component.warehouseCount()).toBe(2);
    expect(component.totalCapacity()).toBe(1500);

  });

  it('should render warehouses in the table', () => {

    component.loadWarehouses();

    http.expectOne('/api/warehouses')
      .flush(sampleWarehouses);

    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelectorAll('tbody tr').length).toBe(2);
    expect(element.textContent).toContain('Poznan Warehouse');
    expect(element.textContent).toContain('Warsaw Warehouse');

  });

  it.each([

    [401, 'Unauthorized',
      'Authentication required or access token expired.'],

    [403, 'Forbidden',
      'You do not have permission to access warehouses.']

  ] as const)(
    'should handle HTTP %s',
    (status, statusText, message) => {

      component.loadWarehouses();

      http.expectOne('/api/warehouses').flush(null, {
        status,
        statusText
      });

      expect(component.loading()).toBe(false);
      expect(component.hasLoaded()).toBe(false);
      expect(component.warehouses()).toEqual([]);
      expect(component.error()).toBe(message);

    }
  );

  it('should handle an empty warehouse list', () => {

    component.loadWarehouses();

    http.expectOne('/api/warehouses').flush([]);

    fixture.detectChanges();

    expect(component.hasLoaded()).toBe(true);
    expect(component.error()).toBeNull();
    expect(component.warehouseCount()).toBe(0);
    expect(component.totalCapacity()).toBe(0);

    expect(fixture.nativeElement.textContent)
      .toContain('No warehouses found.');

  });

  it('should prevent duplicate pending requests', () => {

    component.loadWarehouses();
    component.loadWarehouses();

    http.expectOne('/api/warehouses')
      .flush(sampleWarehouses);

    expect(component.loading()).toBe(false);

  });

  it('should recover after a failed request', () => {

    component.loadWarehouses();

    http.expectOne('/api/warehouses').flush(null, {
      status: 401,
      statusText: 'Unauthorized'
    });

    expect(component.error()).not.toBeNull();

    component.loadWarehouses();

    expect(component.error()).toBeNull();

    http.expectOne('/api/warehouses')
      .flush(sampleWarehouses);

    expect(component.hasLoaded()).toBe(true);
    expect(component.loading()).toBe(false);
    expect(component.warehouseCount()).toBe(2);
    expect(component.error()).toBeNull();

  });

});