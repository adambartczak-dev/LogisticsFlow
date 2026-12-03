import {
  Component,
  inject
} from '@angular/core';

import { RouterLink } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';

import {
  AuthService
} from '../../core/auth/auth-service';

import { WarehousePreview } from './warehouse-preview';

@Component({
  selector: 'app-warehouses-page',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    WarehousePreview
  ],
  template: `
    <section class="warehouses-page">

      <div class="page-heading">

        <div>
          <h1>Warehouses</h1>
          <p>Manage warehouse facilities.</p>
        </div>

        @if (auth.canOperate()) {

          <a
            mat-flat-button
            routerLink="/warehouses/new"
          >
            + Create warehouse
          </a>

        } @else {

          <span class="read-only">
            Read-only access
          </span>

        }

      </div>

      <app-warehouse-preview></app-warehouse-preview>

    </section>
  `,
  styles: [`
    .warehouses-page {
      max-width: 1200px;
      margin: 0 auto;
    }

    .page-heading {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-wrap: wrap;
      gap: 16px;
    }

    h1 {
      margin: 0 0 8px;
      color: #0f172a;
      font-size: 28px;
    }

    p, .read-only {
      margin: 0;
      color: #64748b;
    }
  `]
})
export class WarehousesPage {

  readonly auth = inject(AuthService);

}