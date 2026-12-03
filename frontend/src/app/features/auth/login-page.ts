import {
  Component,
  inject
} from '@angular/core';

import { RouterLink } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';

import {
  AuthService
} from '../../core/auth/auth-service';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule
  ],
  template: `
    <section class="login-page">

      <mat-card appearance="outlined">

        <mat-card-header>

          <mat-card-title>
            Welcome to LogisticsFlow
          </mat-card-title>

          <mat-card-subtitle>
            Warehouse and logistics management
          </mat-card-subtitle>

        </mat-card-header>

        <mat-card-content>

          <p>
            Sign in to manage warehouses,
            products, orders and shipments.
          </p>

          @if (auth.message(); as message) {

            <p class="error" role="alert">
              {{ message }}
            </p>

          }

        </mat-card-content>

        <mat-card-actions>

          @if (auth.initializationFailed()) {

            <button
              mat-flat-button
              (click)="reload()"
            >
              Retry connection
            </button>

          } @else if (auth.authenticated()) {

            <a mat-flat-button routerLink="/dashboard">
              Open LogisticsFlow
            </a>

          } @else {

            <button
              mat-flat-button
              [disabled]="auth.redirecting()"
              (click)="auth.login()"
            >
              Sign in with Keycloak
            </button>

          }

        </mat-card-actions>

      </mat-card>

    </section>
  `,
  styles: [`
    .login-page {
      max-width: 480px;
      margin: 70px auto;
    }

    mat-card-content {
      padding-top: 20px;
      color: #475569;
      line-height: 1.6;
    }

    mat-card-actions {
      padding: 16px;
    }

    .error {
      color: #b91c1c;
    }
  `]
})
export class LoginPage {

  readonly auth = inject(AuthService);

  reload(): void {

    window.location.reload();

  }

}