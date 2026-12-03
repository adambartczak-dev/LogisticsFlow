import {
  DestroyRef,
  inject,
  signal
} from '@angular/core';

import {
  HttpErrorResponse
} from '@angular/common/http';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  EMPTY,
  Observable,
  defer,
  catchError,
  finalize
} from 'rxjs';

import {
  AuthService
} from '../../core/auth/auth-service';

export class OperationSession {

  private readonly auth = inject(AuthService);

  readonly canOperate = this.auth.canOperate;

  readonly busy = signal(false);

  readonly error =
    signal<string | null>(null);

  readonly success =
    signal<string | null>(null);

  constructor(
    private readonly destroyRef: DestroyRef
  ) {}

  run<T>(

    request: () => Observable<T>,

    onSuccess: (result: T) => void,

    successMessage?: string

  ): void {

    if (this.busy()) {
      return;
    }

    this.error.set(null);

    this.success.set(null);

    this.busy.set(true);

    defer(request)
      .pipe(

        catchError((error: unknown) => {

          this.error.set(
            this.getErrorMessage(error)
          );

          return EMPTY;

        }),

        takeUntilDestroyed(this.destroyRef),

        finalize(() => {

          this.busy.set(false);

        })

      )
      .subscribe(result => {

        onSuccess(result);

        if (successMessage) {

          this.success.set(successMessage);

        }

      });

  }

  private getErrorMessage(error: unknown): string {

    if (!(error instanceof HttpErrorResponse)) {

      return 'An unexpected error occurred.';

    }

    const detail = error.error?.detail;

    switch (error.status) {

      case 0:
        return 'Cannot connect to the backend.';

      case 400:
        return typeof detail === 'string'
          ? detail
          : 'Invalid request data.';

      case 401:
        return 'Authentication required or access token expired.';

      case 403:
        return 'You do not have permission to perform this operation.';

      case 404:
        return 'Requested resource was not found. Reload the data.';

      case 409:
        return typeof detail === 'string'
          ? detail
          : 'Business operation conflict.';

      case 500:
      case 502:
      case 503:
      case 504:
        return 'Backend or proxy error. Reload data before retrying.';

      default:
        return `Request failed (HTTP ${error.status}).`;

    }

  }

}

export function upsertById<T extends { id: number }>(

  items: T[],

  updated: T

): T[] {

  const exists = items.some(
    item => item.id === updated.id
  );

  return exists

    ? items.map(item =>
        item.id === updated.id
          ? updated
          : item
      )

    : [updated, ...items];

}