import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
  viewChild
} from '@angular/core';

import { DatePipe } from '@angular/common';

import {
  FormBuilder,
  FormGroupDirective,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';

import { AuthService } from '../../core/auth/auth-service';

import { SalesOrder } from '../orders/sales-order';
import { Shipment } from './shipment';

import { OperationsApi } from '../shared/operations-api';

import {
  OperationSession,
  upsertById
} from '../shared/operation-session';

import { OperationToolbar } from '../shared/operation-toolbar';

@Component({
  selector: 'app-shipments-page',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatTableModule,
    OperationToolbar
  ],
  templateUrl: './shipments-page.html',
  styleUrl: '../shared/operations.css'
})
export class ShipmentsPage {

  private readonly api = inject(OperationsApi);

  private readonly fb =
    inject(FormBuilder).nonNullable;

  private readonly formDirective =
    viewChild(FormGroupDirective);

  readonly auth = inject(AuthService);

  readonly session =
    new OperationSession(inject(DestroyRef));

  readonly loaded = signal(false);

  readonly orders = signal<SalesOrder[]>([]);

  readonly shipments = signal<Shipment[]>([]);

  readonly searchQuery = signal('');

  readonly displayedColumns = computed(() => {

    const columns = [
      'order',
      'tracking',
      'carrier',
      'address',
      'status',
      'updated'
    ];

    return this.auth.canOperate()

      ? [...columns, 'actions']

      : columns;

  });

  readonly reservedOrders = computed(() =>

    this.orders().filter(
      order => order.status === 'RESERVED'
    )

  );

  readonly filteredShipments = computed(() => {

    const query =
      this.searchQuery().trim().toLowerCase();

    return this.shipments().filter(shipment =>

      shipment.trackingNumber
        .toLowerCase()
        .includes(query) ||

      shipment.orderNumber
        .toLowerCase()
        .includes(query)

    );

  });

  readonly form = this.fb.group({

    orderId: [
      0,
      [Validators.required, Validators.min(1)]
    ],

    deliveryAddress: [
      '',
      [
        Validators.required,
        Validators.maxLength(250),
        Validators.pattern(/\S/)
      ]
    ]

  });

  load(): void {

    if (this.session.busy()) {
      return;
    }

    this.loaded.set(false);

    this.session.run(

      () => this.api.loadShipmentsPage(),

      data => {

        this.orders.set(data.orders);
        this.shipments.set(data.shipments);
        this.loaded.set(true);

      }

    );

  }

  submit(): void {

    if (
      !this.auth.canOperate() ||
      !this.loaded() ||
      this.session.busy()
    ) {
      return;
    }

    this.session.success.set(null);
    this.session.error.set(null);

    if (this.form.invalid) {

      this.form.markAllAsTouched();

      return;

    }

    const values = this.form.getRawValue();

    if (!this.reservedOrders().some(
      order => order.id === values.orderId
    )) {

      this.session.error.set(
        'Select an order with RESERVED status.'
      );

      return;

    }

    const confirmed = window.confirm(
      'Create shipment and release the reserved ' +
      'goods from warehouse stock?'
    );

    if (!confirmed) {
      return;
    }

    this.session.run(

      () => this.api.createShipment({

        orderId: values.orderId,

        deliveryAddress:
          values.deliveryAddress.trim()

      }),

      shipment => {

        this.shipments.update(shipments =>
          upsertById(shipments, shipment)
        );

        this.orders.update(orders =>

          orders.map(order =>

            order.id === shipment.orderId

              ? {
                  ...order,
                  status: shipment.orderStatus
                }

              : order

          )

        );

        const directive = this.formDirective();

        if (directive) {

          directive.resetForm();

        } else {

          this.form.reset();

        }

      },

      'Shipment created successfully.'

    );

  }

  refreshStatus(shipment: Shipment): void {

    if (
      !this.auth.canOperate() ||
      !this.loaded() ||
      this.session.busy() ||
      shipment.status === 'DELIVERED'
    ) {
      return;
    }

    this.session.run(

      () => this.api.refreshShipmentStatus(
        shipment.id
      ),

      updated => {

        this.shipments.update(shipments =>
          upsertById(shipments, updated)
        );

      },

      'Shipment status updated successfully.'

    );

  }

}