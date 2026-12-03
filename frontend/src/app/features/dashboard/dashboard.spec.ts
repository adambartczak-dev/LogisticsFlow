import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { Dashboard } from './dashboard';

describe('Dashboard', () => {

  let fixture: ComponentFixture<Dashboard>;

  let component: Dashboard;

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [Dashboard]
    }).compileComponents();

    fixture = TestBed.createComponent(Dashboard);

    component = fixture.componentInstance;

    await fixture.whenStable();

  });

  it('should display all modules initially', () => {

    expect(component.visibleCount()).toBe(6);

    expect(component.selectedCategory()).toBe('all');

    const element =
      fixture.nativeElement as HTMLElement;

    expect(
      element.querySelectorAll('.dashboard-card').length
    ).toBe(6);

  });

  it('should filter catalog modules', () => {

    component.selectCategory('catalog');

    expect(component.visibleCount()).toBe(2);

    expect(
      component.filteredModules().map(module => module.id)
    ).toEqual([
      'warehouses',
      'products'
    ]);

  });

  it('should filter operations modules', () => {

    component.selectCategory('operations');

    expect(component.visibleCount()).toBe(4);

    expect(
      component.filteredModules().map(module => module.id)
    ).toEqual([
      'inventory',
      'orders',
      'shipments',
      'reports'
    ]);

  });

  it('should perform case-insensitive search', () => {

    component.searchQuery.set(' PRODUCTS ');

    expect(component.visibleCount()).toBe(1);

    expect(
      component.filteredModules()[0]?.name
    ).toBe('Products');

  });

  it('should combine search and category filters', () => {

    component.searchQuery.set('products');

    component.selectCategory('operations');

    expect(component.visibleCount()).toBe(0);

  });

  it('should display an empty state when no modules match',
    async () => {

      component.searchQuery.set('xyz123');

      await fixture.whenStable();

      const element =
        fixture.nativeElement as HTMLElement;

      expect(
        element.querySelector('.empty-state')?.textContent
      ).toContain('No modules found.');

      expect(
        element.querySelectorAll('.dashboard-card').length
      ).toBe(0);

    }
  );

  it('should update the search signal and clear filters',
    async () => {

      const element =
        fixture.nativeElement as HTMLElement;

      const searchInput =
        element.querySelector<HTMLInputElement>(
          '#module-search'
        )!;

      searchInput.value = 'products';

      searchInput.dispatchEvent(
        new Event('input', { bubbles: true })
      );

      await fixture.whenStable();

      expect(component.searchQuery()).toBe('products');

      expect(component.visibleCount()).toBe(1);

      component.resetFilters();

      await fixture.whenStable();

      expect(component.searchQuery()).toBe('');

      expect(component.selectedCategory()).toBe('all');

      expect(component.hasActiveFilters()).toBe(false);

      expect(component.visibleCount()).toBe(6);

      expect(searchInput.value).toBe('');

    }
  );

  it('should toggle module descriptions', async () => {

    const element =
      fixture.nativeElement as HTMLElement;

    expect(
      element.querySelectorAll('.module-description').length
    ).toBe(6);

    component.toggleDescriptions();

    await fixture.whenStable();

    expect(component.showDescriptions()).toBe(false);

    expect(
      element.querySelectorAll('.module-description').length
    ).toBe(0);

    component.toggleDescriptions();

    await fixture.whenStable();

    expect(component.showDescriptions()).toBe(true);

    expect(
      element.querySelectorAll('.module-description').length
    ).toBe(6);

  });

});