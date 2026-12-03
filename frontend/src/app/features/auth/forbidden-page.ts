import { Component } from '@angular/core';

import { RouterLink } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-forbidden-page',
  standalone: true,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule
  ],
  template: `
    <mat-card appearance="outlined">

      <mat-card-header>

        <mat-card-title>
          403 — Access denied
        </mat-card-title>

      </mat-card-header>

      <mat-card-content>

        <p>
          You do not have permission
          to access this page.
        </p>

      </mat-card-content>

      <mat-card-actions>

        <a
          mat-stroked-button
          routerLink="/login"
        >
          Return to sign-in page
        </a>

      </mat-card-actions>

    </mat-card>
  `,
  styles: [`
    :host {
      display: block;
      max-width: 560px;
      margin: 40px auto;
    }

    mat-card-content {
      padding-top: 16px;
    }
  `]
})
export class ForbiddenPage {

}