import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient
} from '@angular/common/http';

import {
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { ReportsPage } from './reports-page';

import { LogisticsReport } from './logistics-report';

describe('ReportsPage', () => {

  let component: ReportsPage;

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [ReportsPage],

      providers: [

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    }).compileComponents();

    component = TestBed.createComponent(
      ReportsPage
    ).componentInstance;

  });

  it('should calculate warehouse and inventory metrics',
    () => {

      const report: LogisticsReport = {

        warehouseSummary: {

          warehouseCount: 2,

          totalCapacity: 1500

        },

        warehouses: [

          {
            id: 1,
            code: 'WH-001',
            name: 'Poznan Warehouse',
            capacity: 500
          },

          {
            id: 2,
            code: 'WH-002',
            name: 'Warsaw Warehouse',
            capacity: 1000
          }

        ],

        inventory: [

          {
            id: 1,
            warehouseId: 1,
            warehouseCode: 'WH-001',
            productId: 1,
            sku: 'TS-001',
            productName: 'Temperature Sensor',
            stock: 200,
            reserved: 40,
            availableQuantity: 160
          },

          {
            id: 2,
            warehouseId: 2,
            warehouseCode: 'WH-002',
            productId: 2,
            sku: 'EM-001',
            productName: 'Electric Motor',
            stock: 100,
            reserved: 20,
            availableQuantity: 80
          }

        ],

        orders: [],

        shipments: []

      };

      component.report.set(report);

      expect(component.totalStock()).toBe(300);

      expect(component.totalReserved()).toBe(60);

      expect(component.totalAvailable()).toBe(240);

      expect(component.utilization()).toBe(20);

      expect(
        component.warehouseUtilization()[0]?.percentage
      ).toBe(40);

      expect(
        component.warehouseUtilization()[1]?.percentage
      ).toBe(10);

    }
  );

  it('should handle empty reports without division by zero',
    () => {

      component.report.set({

        warehouseSummary: {

          warehouseCount: 0,

          totalCapacity: 0

        },

        warehouses: [],

        inventory: [],

        orders: [],

        shipments: []

      });

      expect(component.totalStock()).toBe(0);

      expect(component.totalReserved()).toBe(0);

      expect(component.totalAvailable()).toBe(0);

      expect(component.utilization()).toBeNull();

      expect(component.deliveryRate()).toBeNull();

      expect(component.countOrders('RESERVED')).toBe(0);

      expect(component.countShipments('DELIVERED')).toBe(0);

      expect(
        component.warehouseUtilization()
      ).toEqual([]);

    }
  );

});