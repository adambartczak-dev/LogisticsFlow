import {
  Component,
  DestroyRef,
  inject,
  signal,
  viewChild
} from '@angular/core';

import {
  FormBuilder,
  FormControl,
  FormGroupDirective,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { RouterLink } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  EMPTY,
  catchError,
  finalize
} from 'rxjs';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import {
  AuthService
} from '../../core/auth/auth-service';

import { Warehouse } from './warehouse';

import { WarehouseService } from './warehouse-service';

import {
  CreateWarehouseRequest
} from './create-warehouse-request';

@Component({
  selector: 'app-warehouse-create',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressBarModule
  ],
  templateUrl: './warehouse-create.html',
  styleUrl: './warehouse-create.css'
})
export class WarehouseCreate {

  readonly auth = inject(AuthService);

  private readonly formBuilder =
    inject(FormBuilder);

  private readonly warehouseService =
    inject(WarehouseService);

  private readonly destroyRef =
    inject(DestroyRef);

  private readonly formDirective =
    viewChild(FormGroupDirective);

  readonly saving = signal(false);

  readonly error =
    signal<string | null>(null);

  readonly createdWarehouse =
    signal<Warehouse | null>(null);

  readonly form = this.formBuilder.group({

    code: this.formBuilder.nonNullable.control(
      '',
      [
        Validators.required,
        Validators.maxLength(50),
        Validators.pattern(/\S/)
      ]
    ),

    name: this.formBuilder.nonNullable.control(
      '',
      [
        Validators.required,
        Validators.maxLength(150),
        Validators.pattern(/\S/)
      ]
    ),

    capacity: new FormControl<number | null>(
      null,
      [
        Validators.required,
        Validators.min(1),
        Validators.max(2147483647),
        Validators.pattern(/^\d+$/)
      ]
    )

  });

  submit(): void {

    if (
      this.saving() ||
      !this.auth.canOperate()
    ) {
      return;
    }

    this.error.set(null);
    this.createdWarehouse.set(null);

    if (this.form.invalid) {

      this.form.markAllAsTouched();
      return;

    }

    const values = this.form.getRawValue();

    if (values.capacity === null) {
      return;
    }

    const request: CreateWarehouseRequest = {

      code: values.code.trim(),
      name: values.name.trim(),
      capacity: values.capacity

    };

    this.saving.set(true);

    this.warehouseService.createWarehouse(request)
      .pipe(

        catchError((error: unknown) => {

          this.error.set(
            this.getErrorMessage(error)
          );

          return EMPTY;

        }),

        takeUntilDestroyed(this.destroyRef),

        finalize(() => {
          this.saving.set(false);
        })

      )
      .subscribe(warehouse => {

        this.createdWarehouse.set(warehouse);

        const directive = this.formDirective();

        if (directive) {

          directive.resetForm();

        } else {

          this.form.reset();

        }

      });

  }

  private getErrorMessage(error: unknown): string {

    if (!(error instanceof HttpErrorResponse)) {

      return 'An unexpected error occurred.';

    }

    switch (error.status) {

      case 0:
        return 'Cannot connect to the backend.';

      case 400:
        return 'The warehouse data is invalid.';

      case 401:
        return 'Authentication required or access token expired.';

      case 403:
        return 'You do not have permission to create warehouses.';

      case 409:
        return 'Warehouse creation conflict. Check whether the code already exists.';

      case 500:
      case 502:
      case 503:
      case 504:
        return 'Backend or proxy error. Check whether the warehouse was saved before retrying.';

      default:
        return `Request failed (HTTP ${error.status}).`;

    }

  }

}