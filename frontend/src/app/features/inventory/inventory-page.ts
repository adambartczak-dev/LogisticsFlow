import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal
} from '@angular/core';

import {
  FormBuilder,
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
import { InventoryItem } from './inventory-item';

import { OperationsApi } from '../shared/operations-api';

import {
  OperationSession,
  upsertById
} from '../shared/operation-session';

import { OperationToolbar } from '../shared/operation-toolbar';

@Component({
  selector: 'app-inventory-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatTableModule,
    OperationToolbar
  ],
  templateUrl: './inventory-page.html',
  styleUrl: '../shared/operations.css'
})
export class InventoryPage {

  private readonly api = inject(OperationsApi);

  private readonly fb =
    inject(FormBuilder).nonNullable;

  readonly auth = inject(AuthService);

  readonly session =
    new OperationSession(inject(DestroyRef));

  readonly loaded = signal(false);

  readonly warehouses = signal<Warehouse[]>([]);

  readonly products = signal<Product[]>([]);

  readonly inventory = signal<InventoryItem[]>([]);

  readonly selectedWarehouseId = signal(0);

  readonly displayedColumns = [
    'warehouse',
    'product',
    'stock',
    'reserved',
    'available'
  ];

  readonly filteredInventory = computed(() => {

    const warehouseId = this.selectedWarehouseId();

    return this.inventory().filter(item =>
      warehouseId === 0 ||
      item.warehouseId === warehouseId
    );

  });

  readonly form = this.fb.group({

    warehouseId: [
      0,
      [Validators.required, Validators.min(1)]
    ],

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
    ],

    operation:
      this.fb.control<'receive' | 'issue'>(
        'receive'
      )

  });

  load(): void {

    if (this.session.busy()) {
      return;
    }

    this.loaded.set(false);

    this.session.run(

      () => this.api.loadInventoryPage(),

      data => {

        this.warehouses.set(data.warehouses);
        this.products.set(data.products);
        this.inventory.set(data.inventory);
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

    const request = {

      warehouseId: values.warehouseId,
      productId: values.productId,
      quantity: values.quantity

    };

    this.session.run(

      () => values.operation === 'receive'

        ? this.api.receive(request)

        : this.api.issue(request),

      item => {

        this.inventory.update(items =>
          upsertById(items, item)
        );

        this.form.controls.quantity.reset(1);

      },

      values.operation === 'receive'

        ? 'Stock received successfully.'

        : 'Stock issued successfully.'

    );

  }

}