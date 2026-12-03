import { computed, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

export function createAuthStub(
  initialRole: string | null = 'OPERATOR'
) {

  const role = signal<string | null>(initialRole);

  const authenticated = computed(() =>
    role() !== null
  );

  const roles = computed(() => {

    const value = role();

    return value === null ? [] : [value];

  });

  const canRead = computed(() =>

    role() === 'READER' ||
    role() === 'OPERATOR'

  );

  const canOperate = computed(() =>
    role() === 'OPERATOR'
  );

  return {

    role,

    authenticated,

    roles,

    canRead,

    canOperate,

    username: computed(() =>
      role()?.toLowerCase() ?? ''
    ),

    initializationFailed: signal(false),

    redirecting: signal(false),

    message: signal<string | null>(null),

    async initialize(): Promise<void> {},

    async login(): Promise<void> {

      role.set('OPERATOR');

    },

    async logout(): Promise<void> {

      role.set(null);

    },

    async getAccessToken(): Promise<string> {

      if (!authenticated()) {

        throw new HttpErrorResponse({
          status: 401,
          statusText: 'Unauthorized'
        });

      }

      return 'test-token';

    },

    invalidateIfCurrent(token: string): void {

      if (token === 'test-token') {

        role.set(null);

      }

    }

  };

}