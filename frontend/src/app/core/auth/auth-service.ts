import {
  Injectable,
  computed,
  signal
} from '@angular/core';

import { HttpErrorResponse } from '@angular/common/http';

import Keycloak from 'keycloak-js';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly keycloak = new Keycloak({

    url: 'http://localhost:8080',

    realm: 'logisticsflow',

    clientId: 'logisticsflow-web'

  });

  private readonly authenticatedState =
    signal(false);

  private readonly usernameState =
    signal('');

  private readonly rolesState =
    signal<string[]>([]);

  readonly authenticated =
    this.authenticatedState.asReadonly();

  readonly username =
    this.usernameState.asReadonly();

  readonly roles =
    this.rolesState.asReadonly();

  readonly initializationFailed = signal(false);

  readonly redirecting = signal(false);

  readonly message =
    signal<string | null>(null);

  readonly canRead = computed(() =>

    this.authenticated() &&

    (
      this.roles().includes('READER') ||
      this.roles().includes('OPERATOR')
    )

  );

  readonly canOperate = computed(() =>

    this.authenticated() &&
    this.roles().includes('OPERATOR')

  );

  async initialize(): Promise<void> {

    this.keycloak.onAuthSuccess = () => {

      this.syncState();

    };

    this.keycloak.onAuthRefreshSuccess = () => {

      this.syncState();

    };

    this.keycloak.onAuthLogout = () => {

      this.syncState();

    };

    try {

      await this.keycloak.init({

        onLoad: 'check-sso',

        flow: 'standard',

        pkceMethod: 'S256',

        checkLoginIframe: false

      });

      this.syncState();

    } catch {

      this.keycloak.clearToken();

      this.syncState();

      this.initializationFailed.set(true);

      this.message.set(
        'Cannot initialize authentication. Check whether Keycloak is running.'
      );

    }

  }

  async login(): Promise<void> {

    if (
      this.redirecting() ||
      this.initializationFailed()
    ) {
      return;
    }

    this.message.set(null);

    this.redirecting.set(true);

    try {

      await this.keycloak.login({

        redirectUri:
          window.location.origin + '/dashboard'

      });

    } catch {

      this.message.set(
        'Login failed. Please try again.'
      );

    } finally {

      this.redirecting.set(false);

    }

  }

  async logout(): Promise<void> {

    if (this.redirecting()) {
      return;
    }

    this.message.set(null);

    this.redirecting.set(true);

    try {

      await this.keycloak.logout({

        redirectUri:
          window.location.origin + '/login'

      });

    } catch {

      this.message.set(
        'Logout failed. Please try again.'
      );

    } finally {

      this.redirecting.set(false);

    }

  }

  async getAccessToken(): Promise<string> {

    if (!this.authenticated()) {

      throw this.unauthorized();

    }

    try {

      await this.keycloak.updateToken(30);

      this.syncState();

      const token = this.keycloak.token;

      if (!token || !this.authenticated()) {

        throw new Error('Access token unavailable.');

      }

      return token;

    } catch {

      this.expireSession();

      throw this.unauthorized();

    }

  }

  invalidateIfCurrent(token: string): void {

    if (this.keycloak.token === token) {

      this.expireSession();

    }

  }

  private expireSession(): void {

    this.keycloak.clearToken();

    this.syncState();

    this.message.set(

      'Your session is no longer valid. Please sign in again.'

    );

  }

  private syncState(): void {

    const authenticated =
      this.keycloak.authenticated === true;

    this.authenticatedState.set(authenticated);

    const username =
      this.keycloak.tokenParsed?.['preferred_username'];

    this.usernameState.set(

      authenticated && typeof username === 'string'

        ? username

        : ''

    );

    const roles =
      this.keycloak.realmAccess?.roles ?? [];

    this.rolesState.set(

      authenticated

        ? roles.filter(role =>
            role === 'READER' ||
            role === 'OPERATOR'
          )

        : []

    );

  }

  private unauthorized(): HttpErrorResponse {

    return new HttpErrorResponse({

      status: 401,

      statusText: 'Unauthorized'

    });

  }

}