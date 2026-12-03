import { Warehouse } from '../warehouses/warehouse';
import { InventoryItem } from '../inventory/inventory-item';
import { SalesOrder } from '../orders/sales-order';
import { Shipment } from '../shipments/shipment';

export interface WarehouseSummary {

  readonly warehouseCount: number;
  readonly totalCapacity: number;

}

export interface LogisticsReport {

  readonly warehouseSummary: WarehouseSummary;
  readonly warehouses: Warehouse[];
  readonly inventory: InventoryItem[];
  readonly orders: SalesOrder[];
  readonly shipments: Shipment[];

}