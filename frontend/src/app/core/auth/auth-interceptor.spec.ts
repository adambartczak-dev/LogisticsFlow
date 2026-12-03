import { TestBed } from '@angular/core/testing';

import {
  HttpClient,
  HttpErrorResponse,
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { Router } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it,
  vi
} from 'vitest';

import { AuthService } from './auth-service';
import { authInterceptor } from './auth-interceptor';
import { createAuthStub } from './auth-test-stub';

describe('authInterceptor', () => {

  let client: HttpClient;

  let http: HttpTestingController;

  let auth: ReturnType<typeof createAuthStub>;

  const navigateByUrl =
    vi.fn().mockResolvedValue(true);

  beforeEach(() => {

    auth = createAuthStub('OPERATOR');

    navigateByUrl.mockClear();

    TestBed.configureTestingModule({

      providers: [

        provideHttpClient(
          withInterceptors([authInterceptor])
        ),

        provideHttpClientTesting(),

        {
          provide: AuthService,
          useValue: auth
        },

        {
          provide: Router,
          useValue: { navigateByUrl }
        }

      ]

    });

    client = TestBed.inject(HttpClient);

    http = TestBed.inject(HttpTestingController);

  });

  afterEach(() => {

    http.verify();

  });

  it('should attach the access token to API requests', async () => {

    const getToken = vi.spyOn(auth, 'getAccessToken');

    const response = firstValueFrom(
      client.get('/api/warehouses')
    );

    await Promise.resolve();

    const request =
      http.expectOne('/api/warehouses');

    expect(
      request.request.headers.get('Authorization')
    ).toBe('Bearer test-token');

    expect(getToken).toHaveBeenCalledOnce();

    request.flush([]);

    expect(await response).toEqual([]);

  });

  it('should not attach the token to external requests', async () => {

    const getToken = vi.spyOn(auth, 'getAccessToken');

    const url = 'https://example.com/data';

    const response = firstValueFrom(
      client.get(url)
    );

    const request = http.expectOne(url);

    expect(
      request.request.headers.has('Authorization')
    ).toBe(false);

    expect(getToken).not.toHaveBeenCalled();

    request.flush({});

    await response;

  });

  it('should invalidate the session after HTTP 401', async () => {

    const response = firstValueFrom(
      client.get('/api/products')
    );

    const assertion =
      expect(response).rejects.toMatchObject({
        status: 401
      });

    await Promise.resolve();

    const request = http.expectOne('/api/products');

    request.flush(null, {
      status: 401,
      statusText: 'Unauthorized'
    });

    await assertion;

    expect(auth.authenticated()).toBe(false);

    expect(navigateByUrl).toHaveBeenCalledWith('/login');

  });

  it('should preserve the session after HTTP 403', async () => {

    auth.role.set('READER');

    const response = firstValueFrom(
      client.post('/api/products', {})
    );

    const assertion =
      expect(response).rejects.toMatchObject({
        status: 403
      });

    await Promise.resolve();

    const request = http.expectOne('/api/products');

    request.flush(null, {
      status: 403,
      statusText: 'Forbidden'
    });

    await assertion;

    expect(auth.authenticated()).toBe(true);

    expect(navigateByUrl).not.toHaveBeenCalled();

  });

  it('should not send requests without a valid session', async () => {

    auth.role.set(null);

    const response = firstValueFrom(
      client.get('/api/orders')
    );

    await expect(response)
      .rejects.toBeInstanceOf(HttpErrorResponse);

    http.expectNone('/api/orders');

    expect(navigateByUrl).toHaveBeenCalledWith('/login');

  });

});