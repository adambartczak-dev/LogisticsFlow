import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
  viewChild
} from '@angular/core';

import {
  FormBuilder,
  FormGroupDirective,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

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
import { MatTableModule } from '@angular/material/table';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import {
  AuthService
} from '../../core/auth/auth-service';

import { Product } from './product';

import { ProductService } from './product-service';

@Component({
  selector: 'app-products-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatTableModule,
    MatProgressBarModule
  ],
  templateUrl: './products-page.html',
  styleUrl: './products-page.css'
})
export class ProductsPage {

  readonly auth = inject(AuthService);

  private readonly productService =
    inject(ProductService);

  private readonly formBuilder =
    inject(FormBuilder);

  private readonly destroyRef =
    inject(DestroyRef);

  private readonly formDirective =
    viewChild(FormGroupDirective);

  readonly displayedColumns = computed(() =>

    this.auth.canOperate()

      ? ['sku', 'name', 'actions']

      : ['sku', 'name']

  );

  readonly products = signal<Product[]>([]);

  readonly searchQuery = signal('');

  readonly loading = signal(false);

  readonly saving = signal(false);

  readonly hasLoaded = signal(false);

  readonly error = signal<string | null>(null);

  readonly success = signal<string | null>(null);

  readonly editingProduct =
    signal<Product | null>(null);

  readonly busy = computed(() =>
    this.loading() || this.saving()
  );

  readonly filteredProducts = computed(() => {

    const query =
      this.searchQuery().trim().toLowerCase();

    return this.products()
      .filter(product =>

        product.sku.toLowerCase().includes(query) ||
        product.name.toLowerCase().includes(query)

      )
      .sort((first, second) =>

        first.sku.localeCompare(second.sku)

      );

  });

  readonly productCount = computed(() =>
    this.products().length
  );

  readonly form = this.formBuilder.nonNullable.group({

    sku: [
      '',
      [
        Validators.required,
        Validators.maxLength(50),
        Validators.pattern(/\S/)
      ]
    ],

    name: [
      '',
      [
        Validators.required,
        Validators.maxLength(150),
        Validators.pattern(/\S/)
      ]
    ]

  });

  loadProducts(): void {

    if (this.busy()) {
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.success.set(null);
    this.hasLoaded.set(false);
    this.products.set([]);

    this.productService.getProducts()
      .pipe(

        catchError((error: unknown) => {

          this.error.set(this.getErrorMessage(error));

          return EMPTY;

        }),

        takeUntilDestroyed(this.destroyRef),

        finalize(() => {
          this.loading.set(false);
        })

      )
      .subscribe(products => {

        this.products.set(products);
        this.hasLoaded.set(true);

      });

  }

  beginEdit(product: Product): void {

    if (
      this.busy() ||
      !this.auth.canOperate()
    ) {
      return;
    }

    this.error.set(null);
    this.success.set(null);

    this.editingProduct.set(product);

    this.resetForm({
      sku: product.sku,
      name: product.name
    });

  }

  cancelEdit(): void {

    if (this.busy()) {
      return;
    }

    this.editingProduct.set(null);
    this.resetForm();
    this.error.set(null);
    this.success.set(null);

  }

  submit(): void {

    if (
      this.busy() ||
      !this.auth.canOperate()
    ) {
      return;
    }

    this.error.set(null);
    this.success.set(null);

    if (this.form.invalid) {

      this.form.markAllAsTouched();
      return;

    }

    const values = this.form.getRawValue();

    const editedProduct = this.editingProduct();

    this.saving.set(true);

    const request$ = editedProduct

      ? this.productService.updateProduct(
          editedProduct.id,
          {
            name: values.name.trim()
          }
        )

      : this.productService.createProduct(
          {
            sku: values.sku.trim(),
            name: values.name.trim()
          }
        );

    request$
      .pipe(

        catchError((error: unknown) => {

          this.error.set(this.getErrorMessage(error));

          return EMPTY;

        }),

        takeUntilDestroyed(this.destroyRef),

        finalize(() => {
          this.saving.set(false);
        })

      )
      .subscribe(product => {

        if (this.hasLoaded()) {

          this.products.update(products => {

            const exists = products.some(
              current => current.id === product.id
            );

            return exists

              ? products.map(current =>
                  current.id === product.id
                    ? product
                    : current
                )

              : [...products, product];

          });

        }

        this.success.set(

          editedProduct

            ? `Product ${product.sku} updated successfully.`

            : `Product ${product.sku} created successfully.`

        );

        this.editingProduct.set(null);

        this.resetForm();

      });

  }

  private resetForm(
    values = { sku: '', name: '' }
  ): void {

    const directive = this.formDirective();

    if (directive) {

      directive.resetForm(values);

    } else {

      this.form.reset(values);

    }

  }

  private getErrorMessage(error: unknown): string {

    if (!(error instanceof HttpErrorResponse)) {
      return 'An unexpected error occurred.';
    }

    switch (error.status) {

      case 0:
        return 'Cannot connect to the backend.';

      case 400:
        return 'The product data is invalid.';

      case 401:
        return 'Authentication required or access token expired.';

      case 403:
        return 'You do not have permission to perform this operation.';

      case 404:
        return 'Product not found. Reload the product list.';

      case 409:
        return 'Product conflict. Check whether the SKU already exists.';

      case 500:
      case 502:
      case 503:
      case 504:
        return 'Backend or proxy error. Reload products before retrying a save.';

      default:
        return `Request failed (HTTP ${error.status}).`;

    }

  }

}