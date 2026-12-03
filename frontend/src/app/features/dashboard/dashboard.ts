import {
  Component,
  computed,
  inject,
  signal
} from '@angular/core';

import {
  DecimalPipe,
  NgClass,
  TitleCasePipe
} from '@angular/common';

import { FormsModule } from '@angular/forms';

import { DashboardCatalog } from './dashboard-catalog';
import { ModuleFilter } from './dashboard-module';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    FormsModule,
    DecimalPipe,
    NgClass,
    TitleCasePipe
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard {

  private readonly catalog = inject(DashboardCatalog);

  readonly modules = this.catalog.getModules();

  readonly searchQuery = signal('');

  readonly selectedCategory =
    signal<ModuleFilter>('all');

  readonly showDescriptions = signal(true);

  readonly filteredModules = computed(() => {

    const query = this.searchQuery()
      .trim()
      .toLowerCase();

    const category = this.selectedCategory();

    return this.modules.filter(module => {

      const matchesCategory =
        category === 'all' ||
        module.category === category;

      const matchesQuery =
        module.name.toLowerCase().includes(query) ||
        module.description.toLowerCase().includes(query);

      return matchesCategory && matchesQuery;

    });

  });

  readonly visibleCount = computed(() =>

    this.filteredModules().length

  );

  readonly hasActiveFilters = computed(() =>

    this.searchQuery().length > 0 ||
    this.selectedCategory() !== 'all'

  );

  selectCategory(category: ModuleFilter): void {

    this.selectedCategory.set(category);

  }

  toggleDescriptions(): void {

    this.showDescriptions.update(value => !value);

  }

  resetFilters(): void {

    this.searchQuery.set('');

    this.selectedCategory.set('all');

  }

}