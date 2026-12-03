import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal
} from '@angular/core';

import { DecimalPipe } from '@angular/common';

import { HttpErrorResponse } from '@angular/common/http';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  EMPTY,
  map,
  catchError,
  finalize
} from 'rxjs';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { Warehouse } from './warehouse';
import { WarehouseService } from './warehouse-service';

@Component({
  selector: 'app-warehouse-preview',
  standalone: true,
  imports: [
    DecimalPipe,
    MatCardModule,
    MatButtonModule,
    MatTableModule,
    MatProgressBarModule
  ],
  templateUrl: './warehouse-preview.html',
  styleUrl: './warehouse-preview.css'
})
export class WarehousePreview {

  private readonly warehouseService =
    inject(WarehouseService);

  private readonly destroyRef = inject(DestroyRef);

  readonly displayedColumns = [
    'code',
    'name',
    'capacity'
  ];

  readonly warehouses = signal<Warehouse[]>([]);

  readonly loading = signal(false);

  readonly error = signal<string | null>(null);

  readonly hasLoaded = signal(false);

  readonly warehouseCount = computed(() =>
    this.warehouses().length
  );

  readonly totalCapacity = computed(() =>

    this.warehouses().reduce(
      (total, warehouse) => total + warehouse.capacity,
      0
    )

  );

  loadWarehouses(): void {

    if (this.loading()) {
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.hasLoaded.set(false);
    this.warehouses.set([]);

    this.warehouseService
      .getWarehouses()
      .pipe(

        map(warehouses =>
          [...warehouses].sort(
            (first, second) =>
              first.code.localeCompare(second.code)
          )
        ),

        catchError((error: unknown) => {

          this.error.set(
            this.getErrorMessage(error)
          );

          return EMPTY;

        }),

        takeUntilDestroyed(this.destroyRef),

        finalize(() => this.loading.set(false))

      )
      .subscribe(warehouses => {

        this.warehouses.set(warehouses);
        this.hasLoaded.set(true);

      });

  }

  private getErrorMessage(error: unknown): string {

    if (!(error instanceof HttpErrorResponse)) {
      return 'An unexpected error occurred.';
    }

    switch (error.status) {

      case 0:
        return 'Cannot connect to the backend.';

      case 401:
        return 'Authentication required or access token expired.';

      case 403:
        return 'You do not have permission to access warehouses.';

      case 500:
      case 502:
      case 503:
      case 504:
        return 'Backend or proxy error. Check the running services.';

      default:
        return `Request failed (HTTP ${error.status}).`;

    }

  }

}