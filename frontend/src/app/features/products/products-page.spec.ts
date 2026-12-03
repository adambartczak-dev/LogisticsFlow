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

import { AuthService } from '../../core/auth/auth-service';
import { createAuthStub } from '../../core/auth/auth-test-stub';

import { ProductsPage } from './products-page';
import { Product } from './product';

describe('ProductsPage', () => {

  let fixture: ComponentFixture<ProductsPage>;
  let component: ProductsPage;
  let http: HttpTestingController;
  let auth: ReturnType<typeof createAuthStub>;

  const sampleProducts: Product[] = [

    { id: 1, sku: 'TS-001', name: 'Temperature Sensor' },

    { id: 2, sku: 'EM-001', name: 'Electric Motor' },

    { id: 3, sku: 'PLC-001', name: 'PLC Controller' }

  ];

  const newProduct: Product = {
    id: 4,
    sku: 'PS-001',
    name: 'Pressure Sensor'
  };

  function loadSampleProducts(): void {

    component.loadProducts();

    const request = http.expectOne('/api/products');

    expect(request.request.method).toBe('GET');

    request.flush(sampleProducts);

  }

  function fillValidForm(): void {

    component.form.setValue({
      sku: 'PS-001',
      name: 'Pressure Sensor'
    });

  }

  beforeEach(async () => {

    auth = createAuthStub('OPERATOR');

    await TestBed.configureTestingModule({

      imports: [ProductsPage],

      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth }
      ]

    }).compileComponents();

    fixture = TestBed.createComponent(ProductsPage);

    component = fixture.componentInstance;

    http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();

  });

  afterEach(() => http.verify());

  it('should load, sort and filter products', () => {

    loadSampleProducts();

    expect(component.loading()).toBe(false);
    expect(component.hasLoaded()).toBe(true);
    expect(component.productCount()).toBe(3);

    expect(
      component.filteredProducts().map(product => product.sku)
    ).toEqual(['EM-001', 'PLC-001', 'TS-001']);

    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelectorAll('tbody tr').length
    ).toBe(3);

    component.searchQuery.set(' MOTOR ');

    expect(component.filteredProducts().length).toBe(1);

    expect(component.filteredProducts()[0]?.sku).toBe('EM-001');

    component.searchQuery.set('xyz123');

    expect(component.filteredProducts()).toEqual([]);

    http.expectNone('/api/products');

  });

  it('should handle an empty product catalog', () => {

    component.loadProducts();

    http.expectOne('/api/products').flush([]);

    fixture.detectChanges();

    expect(component.hasLoaded()).toBe(true);
    expect(component.productCount()).toBe(0);

    expect(fixture.nativeElement.textContent)
      .toContain('No products found.');

  });

  it('should create a product and update the catalog', () => {

    loadSampleProducts();

    fillValidForm();

    component.form.controls.sku.setValue(' PS-001 ');

    component.submit();

    expect(component.saving()).toBe(true);

    const request = http.expectOne('/api/products');

    expect(request.request.method).toBe('POST');

    expect(request.request.body).toEqual({
      sku: 'PS-001',
      name: 'Pressure Sensor'
    });

    request.flush(newProduct, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.saving()).toBe(false);
    expect(component.productCount()).toBe(4);

    expect(component.success()).toBe(
      'Product PS-001 created successfully.'
    );

    expect(component.form.controls.sku.value).toBe('');

  });

  it('should not treat an unloaded catalog as complete', () => {

    fillValidForm();

    component.submit();

    http.expectOne('/api/products').flush(newProduct, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.hasLoaded()).toBe(false);
    expect(component.products()).toEqual([]);

    expect(component.success()).toBe(
      'Product PS-001 created successfully.'
    );

  });

  it('should reject invalid product data', () => {

    component.submit();

    expect(component.form.invalid).toBe(true);
    expect(component.form.controls.sku.touched).toBe(true);

    fillValidForm();

    component.form.controls.sku.setValue('   ');

    expect(component.form.controls.sku.invalid).toBe(true);

    component.form.controls.sku.setValue('X'.repeat(51));

    expect(component.form.controls.sku.invalid).toBe(true);

    component.form.controls.sku.setValue('PS-001');

    component.form.controls.name.setValue('X'.repeat(151));

    expect(component.form.controls.name.invalid).toBe(true);

    component.submit();

    http.expectNone('/api/products');

  });

  it('should edit a product without updating its SKU', () => {

    loadSampleProducts();

    const product = sampleProducts[0]!;

    component.beginEdit(product);

    fixture.detectChanges();

    expect(component.editingProduct()).toEqual(product);

    expect(component.form.controls.sku.value).toBe('TS-001');

    const element = fixture.nativeElement as HTMLElement;

    expect(
      element.querySelector<HTMLInputElement>('#product-sku')!.readOnly
    ).toBe(true);

    component.form.controls.name.setValue(
      'Temperature Sensor PT100'
    );

    component.submit();

    const request = http.expectOne('/api/products/1');

    expect(request.request.method).toBe('PUT');

    expect(request.request.body).toEqual({
      name: 'Temperature Sensor PT100'
    });

    request.flush({
      id: 1,
      sku: 'TS-001',
      name: 'Temperature Sensor PT100'
    });

    expect(component.productCount()).toBe(3);

    expect(
      component.products().find(product => product.id === 1)?.name
    ).toBe('Temperature Sensor PT100');

    expect(component.editingProduct()).toBeNull();

    expect(component.success()).toBe(
      'Product TS-001 updated successfully.'
    );

  });

  it.each([

    [401, 'Unauthorized',
      'Authentication required or access token expired.'],

    [403, 'Forbidden',
      'You do not have permission to perform this operation.'],

    [409, 'Conflict',
      'Product conflict. Check whether the SKU already exists.']

  ] as const)(
    'should handle HTTP %s',
    (status, statusText, message) => {

      fillValidForm();

      component.submit();

      http.expectOne('/api/products').flush(null, {
        status,
        statusText
      });

      expect(component.saving()).toBe(false);
      expect(component.error()).toBe(message);
      expect(component.success()).toBeNull();

      expect(component.form.getRawValue()).toEqual({
        sku: 'PS-001',
        name: 'Pressure Sensor'
      });

    }
  );

  it('should prevent multiple simultaneous requests', () => {

    fillValidForm();

    component.submit();
    component.submit();
    component.loadProducts();

    const request = http.expectOne('/api/products');

    expect(request.request.method).toBe('POST');

    request.flush(newProduct, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.busy()).toBe(false);

  });

  it('should hide editing controls and block reader submissions', () => {

    auth.role.set('READER');

    loadSampleProducts();

    fixture.detectChanges();

    expect(component.displayedColumns())
      .toEqual(['sku', 'name']);

    expect(
      fixture.nativeElement.querySelector('.editor-card')
    ).toBeNull();

    component.beginEdit(sampleProducts[0]!);

    expect(component.editingProduct()).toBeNull();

    fillValidForm();

    component.submit();

    http.expectNone('/api/products');

  });

});