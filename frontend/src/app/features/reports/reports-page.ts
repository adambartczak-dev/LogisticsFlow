import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal
} from '@angular/core';

import {
  DatePipe,
  DecimalPipe
} from '@angular/common';

import { MatCardModule } from '@angular/material/card';

import { LogisticsReport } from './logistics-report';
import { OrderStatus } from '../orders/sales-order';
import { ShipmentStatus } from '../shipments/shipment';

import { OperationsApi } from '../shared/operations-api';
import { OperationSession } from '../shared/operation-session';
import { OperationToolbar } from '../shared/operation-toolbar';

@Component({
  selector: 'app-reports-page',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    MatCardModule,
    OperationToolbar
  ],
  templateUrl: './reports-page.html',
  styleUrl: '../shared/operations.css'
})
export class ReportsPage {

  private readonly api = inject(OperationsApi);

  readonly session =
    new OperationSession(inject(DestroyRef));

  readonly report =
    signal<LogisticsReport | null>(null);

  readonly loadedAt =
    signal<string | null>(null);

  readonly totalStock = computed(() =>

    this.report()?.inventory.reduce(
      (total, item) => total + item.stock,
      0
    ) ?? 0

  );

  readonly totalReserved = computed(() =>

    this.report()?.inventory.reduce(
      (total, item) => total + item.reserved,
      0
    ) ?? 0

  );

  readonly totalAvailable = computed(() =>

    this.report()?.inventory.reduce(
      (total, item) => total + item.availableQuantity,
      0
    ) ?? 0

  );

  readonly utilization = computed(() => {

    const capacity =
      this.report()?.warehouseSummary.totalCapacity ?? 0;

    return capacity > 0

      ? this.totalStock() / capacity * 100

      : null;

  });

  readonly warehouseUtilization = computed(() => {

    const report = this.report();

    if (!report) {
      return [];
    }

    return report.warehouses.map(warehouse => {

      const stock = report.inventory

        .filter(item =>
          item.warehouseId === warehouse.id
        )

        .reduce(
          (total, item) => total + item.stock,
          0
        );

      const percentage = warehouse.capacity > 0

        ? stock / warehouse.capacity * 100

        : 0;

      return {

        id: warehouse.id,
        code: warehouse.code,
        stock,
        capacity: warehouse.capacity,
        percentage,
        barWidth: Math.min(
          100,
          Math.max(0, percentage)
        )

      };

    });

  });

  readonly orderStatuses:
    readonly OrderStatus[] = [

      'RESERVED',
      'CANCELLED',
      'SHIPPED'

    ];

  readonly shipmentStatuses:
    readonly ShipmentStatus[] = [

      'DISPATCHED',
      'IN_TRANSIT',
      'DELIVERED'

    ];

  readonly deliveryRate = computed(() => {

    const shipments =
      this.report()?.shipments ?? [];

    if (shipments.length === 0) {
      return null;
    }

    const delivered = shipments.filter(
      shipment => shipment.status === 'DELIVERED'
    ).length;

    return delivered / shipments.length * 100;

  });

  countOrders(status: OrderStatus): number {

    return this.report()?.orders.filter(
      order => order.status === status
    ).length ?? 0;

  }

  countShipments(status: ShipmentStatus): number {

    return this.report()?.shipments.filter(
      shipment => shipment.status === status
    ).length ?? 0;

  }

  load(): void {

    if (this.session.busy()) {
      return;
    }

    this.report.set(null);
    this.loadedAt.set(null);

    this.session.run(

      () => this.api.loadReport(),

      report => {

        this.report.set(report);

        this.loadedAt.set(
          new Date().toISOString()
        );

      },

      'Report loaded successfully.'

    );

  }

}