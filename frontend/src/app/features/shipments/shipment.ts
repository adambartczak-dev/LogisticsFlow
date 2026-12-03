import { OrderStatus } from '../orders/sales-order';

export type ShipmentStatus =
  'DISPATCHED' |
  'IN_TRANSIT' |
  'DELIVERED';

export interface Shipment {

  readonly id: number;
  readonly orderId: number;
  readonly orderNumber: string;
  readonly customerName: string;
  readonly warehouseId: number;
  readonly warehouseCode: string;
  readonly orderStatus: OrderStatus;
  readonly trackingNumber: string;
  readonly carrier: string;
  readonly deliveryAddress: string;
  readonly status: ShipmentStatus;
  readonly dispatchedAt: string;
  readonly updatedAt: string;

}

export interface CreateShipmentRequest {

  readonly orderId: number;
  readonly deliveryAddress: string;

}