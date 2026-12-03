export type ModuleCategory =
  'catalog' | 'operations';

export type ModuleFilter =
  'all' | ModuleCategory;

export interface DashboardModule {
  readonly id: string;
  readonly name: string;
  readonly description: string;
  readonly category: ModuleCategory;
}