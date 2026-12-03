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

import { Warehouse } from '../warehouses/warehouse';
import { Product } from '../products/product';
import { SalesOrder } from './sales-order';

import { OperationsApi } from '../shared/operations-api';

import {
  OperationSession,
  upsertById
} from '../shared/operation-session';

import { OperationToolbar } from '../shared/operation-toolbar';

@Component({
  selector: 'app-orders-page',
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
  templateUrl: './orders-page.html',
  styleUrl: '../shared/operations.css'
})
export class OrdersPage {

  private readonly api = inject(OperationsApi);

  private readonly fb =
    inject(FormBuilder).nonNullable;

  private readonly formDirective =
    viewChild(FormGroupDirective);

  readonly auth = inject(AuthService);

  readonly session =
    new OperationSession(inject(DestroyRef));

  readonly loaded = signal(false);

  readonly warehouses = signal<Warehouse[]>([]);

  readonly products = signal<Product[]>([]);

  readonly orders = signal<SalesOrder[]>([]);

  readonly displayedColumns = computed(() => {

    const columns = [
      'number',
      'customer',
      'warehouse',
      'items',
      'status',
      'created'
    ];

    return this.auth.canOperate()

      ? [...columns, 'actions']

      : columns;

  });

  readonly form = this.fb.group({

    orderNumber: [
      '',
      [
        Validators.required,
        Validators.maxLength(50),
        Validators.pattern(/\S/)
      ]
    ],

    customerName: [
      '',
      [
        Validators.required,
        Validators.maxLength(150),
        Validators.pattern(/\S/)
      ]
    ],

    warehouseId: [
      0,
      [Validators.required, Validators.min(1)]
    ],

    items: this.fb.array(
      [this.createItem()]
    )

  });

  get items() {

    return this.form.controls.items;

  }

  private createItem() {

    return this.fb.group({

      productId: [
        0,
        [Validators.required, Validators.min(1)]
      ],

      quantity: [
        1,
        [
          Validators.required,
          Validators.min(1),
          Validators.max(2147483647),
          Validators.pattern(/^\d+$/)
        ]
      ]

    });

  }

  addItem(): void {

    if (
      this.auth.canOperate() &&
      !this.session.busy()
    ) {

      this.items.push(this.createItem());

    }

  }

  removeItem(index: number): void {

    if (
      this.auth.canOperate() &&
      !this.session.busy() &&
      this.items.length > 1
    ) {

      this.items.removeAt(index);

    }

  }

  load(): void {

    if (this.session.busy()) {
      return;
    }

    this.loaded.set(false);

    this.session.run(

      () => this.api.loadOrdersPage(),

      data => {

        this.warehouses.set(data.warehouses);
        this.products.set(data.products);
        this.orders.set(data.orders);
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

    this.session.error.set(null);
    this.session.success.set(null);

    if (
      this.form.invalid ||
      this.items.length === 0
    ) {

      this.form.markAllAsTouched();

      return;

    }

    const values = this.form.getRawValue();

    const productIds = values.items.map(
      item => item.productId
    );

    if (
      new Set(productIds).size !== productIds.length
    ) {

      this.session.error.set(
        'Duplicate products are not allowed in an order.'
      );

      return;

    }

    const request = {

      orderNumber: values.orderNumber.trim(),
      customerName: values.customerName.trim(),
      warehouseId: values.warehouseId,
      items: values.items

    };

    this.session.run(

      () => this.api.createOrder(request),

      order => {

        this.orders.update(orders =>
          upsertById(orders, order)
        );

        this.items.clear();
        this.items.push(this.createItem());

        const directive = this.formDirective();

        if (directive) {

          directive.resetForm();

        } else {

          this.form.reset();

        }

      },

      'Order created and stock reserved successfully.'

    );

  }

  cancelOrder(order: SalesOrder): void {

    if (
      !this.auth.canOperate() ||
      !this.loaded() ||
      this.session.busy() ||
      order.status !== 'RESERVED'
    ) {
      return;
    }

    const confirmed = window.confirm(
      `Cancel order ${order.orderNumber}? ` +
      'Reserved stock will be released.'
    );

    if (!confirmed) {
      return;
    }

    this.session.run(

      () => this.api.cancelOrder(order.id),

      updated => {

        this.orders.update(orders =>
          upsertById(orders, updated)
        );

      },

      'Order cancelled and stock reservation released.'

    );

  }

}