export interface Product {

  readonly id: number;

  readonly sku: string;

  readonly name: string;

}

export interface CreateProductRequest {

  readonly sku: string;

  readonly name: string;

}

export interface UpdateProductRequest {

  readonly name: string;

}