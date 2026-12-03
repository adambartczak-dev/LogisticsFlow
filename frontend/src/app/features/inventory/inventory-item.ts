export interface InventoryItem {

  readonly id: number;
  readonly warehouseId: number;
  readonly warehouseCode: string;
  readonly productId: number;
  readonly sku: string;
  readonly productName: string;
  readonly stock: number;
  readonly reserved: number;
  readonly availableQuantity: number;

}

export interface InventoryOperationRequest {

  readonly warehouseId: number;
  readonly productId: number;
  readonly quantity: number;

}