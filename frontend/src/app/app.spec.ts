import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  provideRouter,
  Router
} from '@angular/router';

import { provideHttpClient } from '@angular/common/http';

import {
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { App } from './app';
import { routes } from './app.routes';

import { AuthService } from './core/auth/auth-service';
import { createAuthStub } from './core/auth/auth-test-stub';

describe('App', () => {

  let fixture: ComponentFixture<App>;

  let router: Router;

  let auth: ReturnType<typeof createAuthStub>;

  function element(): HTMLElement {

    return fixture.nativeElement as HTMLElement;

  }

  async function navigate(url: string): Promise<void> {

    await router.navigateByUrl(url);

    await fixture.whenStable();

    fixture.detectChanges();

  }

  beforeEach(async () => {

    auth = createAuthStub('OPERATOR');

    await TestBed.configureTestingModule({

      imports: [App],

      providers: [

        provideRouter(routes),

        provideHttpClient(),

        provideHttpClientTesting(),

        {
          provide: AuthService,
          useValue: auth
        }

      ]

    }).compileComponents();

    fixture = TestBed.createComponent(App);

    router = TestBed.inject(Router);

    fixture.detectChanges();

  });

  it('should create the application', () => {

    expect(fixture.componentInstance).toBeTruthy();

  });

  it('should render the application name', () => {

    expect(
      element().querySelector('app-header .brand')
        ?.textContent?.trim()
    ).toBe('LogisticsFlow');

  });

  it('should redirect root URL to dashboard', async () => {

    await navigate('/');

    expect(router.url).toBe('/dashboard');

    expect(
      element().querySelector('app-dashboard h1')
        ?.textContent?.trim()
    ).toBe('Dashboard');

  });

  it.each([

    ['/warehouses', 'app-warehouses-page', 'Warehouses'],

    ['/products', 'app-products-page', 'Products'],

    ['/inventory', 'app-inventory-page', 'Inventory'],

    ['/orders', 'app-orders-page', 'Orders'],

    ['/shipments', 'app-shipments-page', 'Shipments'],

    ['/reports', 'app-reports-page', 'Reports']

  ])(
    'should render %s',
    async (url, selector, heading) => {

      await navigate(url);

      expect(router.url).toBe(url);

      expect(
        element().querySelector(`${selector} h1`)
          ?.textContent?.trim()
      ).toBe(heading);

      expect(
        element().querySelector('.navigation-item.active')
          ?.textContent?.trim()
      ).toBe(heading);

      expect(
        element().querySelector('app-dashboard')
      ).toBeNull();

      if (url === '/warehouses') {

        expect(
          element().querySelector('app-warehouse-preview')
        ).not.toBeNull();

      }

    }
  );

  it('should allow operator to create warehouses', async () => {

    await navigate('/warehouses/new');

    expect(
      element().querySelector('app-warehouse-create h1')
        ?.textContent?.trim()
    ).toBe('Create warehouse');

    expect(
      element().querySelector('.navigation-item.active')
        ?.textContent?.trim()
    ).toBe('Warehouses');

  });

  it('should redirect unknown URLs to dashboard', async () => {

    await navigate('/unknown-page');

    expect(router.url).toBe('/dashboard');

  });

  it('should redirect unauthenticated users to login', async () => {

    auth.role.set(null);

    await navigate('/orders');

    expect(router.url).toBe('/login');

    expect(
      element().querySelector('app-login-page')
    ).not.toBeNull();

    expect(
      element().querySelector('app-sidebar')
    ).toBeNull();

  });

  it('should deny warehouse creation for reader', async () => {

    auth.role.set('READER');

    await navigate('/warehouses/new');

    expect(router.url).toBe('/forbidden');

    expect(
      element().querySelector('app-forbidden-page')
    ).not.toBeNull();

  });

  it('should allow reader to access reports', async () => {

    auth.role.set('READER');

    await navigate('/reports');

    expect(router.url).toBe('/reports');

  });

  it('should deny access without a recognized role', async () => {

    auth.role.set('OTHER');

    await navigate('/dashboard');

    expect(router.url).toBe('/forbidden');

  });

});