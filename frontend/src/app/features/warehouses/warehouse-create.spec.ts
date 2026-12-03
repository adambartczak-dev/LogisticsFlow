import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { provideRouter } from '@angular/router';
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

import { WarehouseCreate } from './warehouse-create';
import { Warehouse } from './warehouse';

describe('WarehouseCreate', () => {

  let fixture: ComponentFixture<WarehouseCreate>;
  let component: WarehouseCreate;
  let http: HttpTestingController;
  let auth: ReturnType<typeof createAuthStub>;

  const createdWarehouse: Warehouse = {
    id: 4,
    code: 'WH-101',
    name: 'Wroclaw Warehouse',
    capacity: 1200
  };

  function fillValidForm(): void {

    component.form.setValue({
      code: 'WH-101',
      name: 'Wroclaw Warehouse',
      capacity: 1200
    });

  }

  beforeEach(async () => {

    auth = createAuthStub('OPERATOR');

    await TestBed.configureTestingModule({

      imports: [WarehouseCreate],

      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth }
      ]

    }).compileComponents();

    fixture = TestBed.createComponent(WarehouseCreate);

    component = fixture.componentInstance;

    http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();

  });

  afterEach(() => http.verify());

  it('should reject an empty form', () => {

    component.submit();

    expect(component.form.invalid).toBe(true);

    expect(component.form.controls.code.touched).toBe(true);
    expect(component.form.controls.name.touched).toBe(true);
    expect(component.form.controls.capacity.touched).toBe(true);
    expect(component.saving()).toBe(false);

    http.expectNone('/api/warehouses');

  });

  it('should reject invalid warehouse values', () => {

    fillValidForm();

    for (const code of ['   ', 'X'.repeat(51)]) {

      component.form.controls.code.setValue(code);

      expect(component.form.controls.code.invalid).toBe(true);

    }

    component.form.controls.code.setValue('WH-101');

    for (const name of ['   ', 'X'.repeat(151)]) {

      component.form.controls.name.setValue(name);

      expect(component.form.controls.name.invalid).toBe(true);

    }

    component.form.controls.name.setValue('Wroclaw Warehouse');

    for (const capacity of [0, -1, 10.5, 2147483648]) {

      component.form.controls.capacity.setValue(capacity);

      expect(component.form.controls.capacity.invalid).toBe(true);

    }

    component.submit();

    http.expectNone('/api/warehouses');

  });

  it('should create a warehouse with valid data', () => {

    fillValidForm();

    component.form.controls.code.setValue(' WH-101 ');
    component.form.controls.name.setValue(' Wroclaw Warehouse ');

    expect(component.form.valid).toBe(true);

    component.submit();

    expect(component.saving()).toBe(true);

    const request = http.expectOne('/api/warehouses');

    expect(request.request.method).toBe('POST');

    expect(request.request.body).toEqual({
      code: 'WH-101',
      name: 'Wroclaw Warehouse',
      capacity: 1200
    });

    request.flush(createdWarehouse, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.createdWarehouse()).toEqual(createdWarehouse);
    expect(component.saving()).toBe(false);
    expect(component.error()).toBeNull();

    expect(component.form.getRawValue()).toEqual({
      code: '',
      name: '',
      capacity: null
    });

    expect(component.form.pristine).toBe(true);

    fixture.detectChanges();

    expect(fixture.nativeElement.textContent)
      .toContain('Warehouse created successfully.');

  });

  it.each([

    [400, 'Bad Request', 'The warehouse data is invalid.'],

    [401, 'Unauthorized',
      'Authentication required or access token expired.'],

    [403, 'Forbidden',
      'You do not have permission to create warehouses.'],

    [409, 'Conflict',
      'Warehouse creation conflict. Check whether the code already exists.']

  ] as const)(
    'should handle HTTP %s',
    (status, statusText, message) => {

      fillValidForm();

      component.submit();

      http.expectOne('/api/warehouses').flush(null, {
        status,
        statusText
      });

      expect(component.saving()).toBe(false);
      expect(component.createdWarehouse()).toBeNull();
      expect(component.error()).toBe(message);

      expect(component.form.getRawValue()).toEqual({
        code: 'WH-101',
        name: 'Wroclaw Warehouse',
        capacity: 1200
      });

    }
  );

  it('should prevent duplicate pending submissions', () => {

    fillValidForm();

    component.submit();
    component.submit();

    http.expectOne('/api/warehouses').flush(createdWarehouse, {
      status: 201,
      statusText: 'Created'
    });

    expect(component.saving()).toBe(false);

  });

  it('should update the form control from the input', async () => {

    const element = fixture.nativeElement as HTMLElement;

    const input =
      element.querySelector<HTMLInputElement>('#warehouse-code')!;

    input.value = 'WH-202';

    input.dispatchEvent(
      new Event('input', { bubbles: true })
    );

    await fixture.whenStable();

    expect(component.form.controls.code.value).toBe('WH-202');

    http.expectNone('/api/warehouses');

  });

  it('should prevent reader from creating warehouses', () => {

    auth.role.set('READER');

    fillValidForm();

    component.submit();

    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelector('form')
    ).toBeNull();

    http.expectNone('/api/warehouses');

  });

});