import { inject } from '@angular/core';

import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';

import { Router } from '@angular/router';

import {
  defer,
  switchMap,
  catchError,
  throwError
} from 'rxjs';

import { AuthService } from './auth-service';

export const authInterceptor: HttpInterceptorFn = (
  request,
  next
) => {

  if (!request.url.startsWith('/api/')) {

    return next(request);

  }

  const auth = inject(AuthService);

  const router = inject(Router);

  return defer(() => auth.getAccessToken())

    .pipe(

      switchMap(token => {

        const authenticatedRequest =
          request.clone({

            setHeaders: {

              Authorization: `Bearer ${token}`

            }

          });

        return next(authenticatedRequest).pipe(

          catchError((error: unknown) => {

            if (
              error instanceof HttpErrorResponse &&
              error.status === 401
            ) {

              auth.invalidateIfCurrent(token);

            }

            return throwError(() => error);

          })

        );

      }),

      catchError((error: unknown) => {

        if (
          error instanceof HttpErrorResponse &&
          error.status === 401 &&
          !auth.authenticated()
        ) {

          void router.navigateByUrl('/login')
            .catch(() => undefined);

        }

        return throwError(() => error);

      })

    );

};