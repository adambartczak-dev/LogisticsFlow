import { Routes } from '@angular/router';

import {
  authGuard,
  operatorGuard
} from './core/auth/auth-guard';

import { LoginPage }
  from './features/auth/login-page';

import { ForbiddenPage }
  from './features/auth/forbidden-page';

import { Dashboard }
  from './features/dashboard/dashboard';

import { WarehousesPage }
  from './features/warehouses/warehouses-page';

import { WarehouseCreate }
  from './features/warehouses/warehouse-create';

import { ProductsPage }
  from './features/products/products-page';

import { InventoryPage }
  from './features/inventory/inventory-page';

import { OrdersPage }
  from './features/orders/orders-page';

import { ShipmentsPage }
  from './features/shipments/shipments-page';

import { ReportsPage }
  from './features/reports/reports-page';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },

  {
    path: 'login',
    component: LoginPage,
    title: 'Sign in | LogisticsFlow'
  },

  {
    path: 'forbidden',
    component: ForbiddenPage,
    title: 'Access denied | LogisticsFlow'
  },

  {
    path: 'dashboard',
    component: Dashboard,
    canActivate: [authGuard],
    title: 'Dashboard | LogisticsFlow'
  },

  {
    path: 'warehouses/new',
    component: WarehouseCreate,
    canActivate: [operatorGuard],
    title: 'Create warehouse | LogisticsFlow'
  },

  {
    path: 'warehouses',
    component: WarehousesPage,
    canActivate: [authGuard],
    title: 'Warehouses | LogisticsFlow'
  },

  {
    path: 'products',
    component: ProductsPage,
    canActivate: [authGuard],
    title: 'Products | LogisticsFlow'
  },

  {
    path: 'inventory',
    component: InventoryPage,
    canActivate: [authGuard],
    title: 'Inventory | LogisticsFlow'
  },

  {
    path: 'orders',
    component: OrdersPage,
    canActivate: [authGuard],
    title: 'Orders | LogisticsFlow'
  },

  {
    path: 'shipments',
    component: ShipmentsPage,
    canActivate: [authGuard],
    title: 'Shipments | LogisticsFlow'
  },

  {
    path: 'reports',
    component: ReportsPage,
    canActivate: [authGuard],
    title: 'Reports | LogisticsFlow'
  },

  {
    path: '**',
    redirectTo: 'dashboard'
  }

];