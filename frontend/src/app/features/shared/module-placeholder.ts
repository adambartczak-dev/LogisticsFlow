import {
  Component,
  inject
} from '@angular/core';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

@Component({
  selector: 'app-module-placeholder',
  standalone: true,
  imports: [
    RouterLink
  ],
  template: `
    <section class="module-page">

      <h1>{{ title }}</h1>

      <div class="placeholder-card">

        <h2>Module under development</h2>

        <p>
          This module will be implemented
          in a later stage.
        </p>

        <a routerLink="/dashboard">
          Back to dashboard
        </a>

      </div>

    </section>
  `,
  styles: [`
    .module-page {
      max-width: 1200px;
      margin: 0 auto;
    }

    h1 {
      margin: 0 0 24px;
      color: #0f172a;
      font-size: 28px;
    }

    .placeholder-card {
      padding: 32px;
      border: 1px solid #e2e8f0;
      border-radius: 10px;
      background-color: #ffffff;
    }

    h2 {
      margin-top: 0;
      color: #334155;
    }

    p {
      color: #64748b;
    }

    a {
      color: #2563eb;
    }
  `]
})
export class ModulePlaceholder {

  private readonly route = inject(ActivatedRoute);

  readonly title: string =
    this.route.snapshot.data['title'] ?? 'Module';

}