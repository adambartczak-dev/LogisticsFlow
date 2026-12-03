import { Injectable } from '@angular/core';

import { DashboardModule } from './dashboard-module';

@Injectable({
  providedIn: 'root'
})
export class DashboardCatalog {

  private readonly modules: readonly DashboardModule[] = [

    {
      id: 'warehouses',
      name: 'Warehouses',
      description: 'Manage warehouse facilities.',
      category: 'catalog'
    },

    {
      id: 'products',
      name: 'Products',
      description: 'Manage the product catalog.',
      category: 'catalog'
    },

    {
      id: 'inventory',
      name: 'Inventory',
      description: 'Monitor stock and reservations.',
      category: 'operations'
    },

    {
      id: 'orders',
      name: 'Orders',
      description: 'Manage customer orders.',
      category: 'operations'
    },

    {
      id: 'shipments',
      name: 'Shipments',
      description: 'Track shipment deliveries.',
      category: 'operations'
    },

    {
      id: 'reports',
      name: 'Reports',
      description: 'Analyze logistics performance.',
      category: 'operations'
    }

  ];

  getModules(): readonly DashboardModule[] {

    return this.modules;

  }

}