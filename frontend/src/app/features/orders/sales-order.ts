export type OrderStatus =
  'RESERVED' |
  'CANCELLED' |
  'SHIPPED';

export interface OrderItem {

  readonly id: number;
  readonly productId: number;
  readonly sku: string;
  readonly productName: string;
  readonly quantity: number;

}

export interface SalesOrder {

  readonly id: number;
  readonly orderNumber: string;
  readonly customerName: string;
  readonly warehouseId: number;
  readonly warehouseCode: string;
  readonly status: OrderStatus;
  readonly createdAt: string;
  readonly items: OrderItem[];
  readonly totalQuantity: number;

}

export interface CreateOrderItemRequest {

  readonly productId: number;
  readonly quantity: number;

}

export interface CreateOrderRequest {

  readonly orderNumber: string;
  readonly customerName: string;
  readonly warehouseId: number;
  readonly items: CreateOrderItemRequest[];

}