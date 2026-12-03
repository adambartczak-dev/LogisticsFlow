import {
  Component,
  input,
  output
} from '@angular/core';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import {
  OperationSession
} from './operation-session';

@Component({
  selector: 'app-operation-toolbar',
  standalone: true,
  imports: [
    MatCardModule,
    MatButtonModule,
    MatProgressBarModule
  ],
  template: `
    <mat-card appearance="outlined">

      <mat-card-content>

        <div class="toolbar">

          <button
            mat-flat-button
            type="button"
            [disabled]="session().busy()"
            (click)="load.emit()"
          >
            Load / refresh data
          </button>

          @if (!session().canOperate()) {

            <span class="note">
              Read-only access
            </span>

          }

        </div>

        @if (session().busy()) {

          <mat-progress-bar
            mode="indeterminate"
            aria-label="Processing request"
          ></mat-progress-bar>

        }

        @if (session().error(); as message) {

          <p class="error" role="alert">
            {{ message }}
          </p>

        }

        @if (session().success(); as message) {

          <p class="success" role="status">
            {{ message }}
          </p>

        }

      </mat-card-content>

    </mat-card>
  `,
  styles: [`
    .toolbar {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 16px;
    }

    .note {
      color: #64748b;
      font-size: 13px;
    }

    mat-progress-bar {
      margin-top: 16px;
    }

    .error,
    .success {
      padding: 14px;
      border-radius: 6px;
      font-size: 14px;
    }

    .error {
      background: #fef2f2;
      color: #b91c1c;
    }

    .success {
      background: #f0fdf4;
      color: #166534;
    }
  `]
})
export class OperationToolbar {

  readonly session =
    input.required<OperationSession>();

  readonly load = output<void>();

}