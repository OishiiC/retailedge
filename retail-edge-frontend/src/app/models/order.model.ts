export enum OrderStatus {
    PENDING = 'PENDING',
    PROCESSING = 'PROCESSING',
    SHIPPED = 'SHIPPED',
    DELIVERED = 'DELIVERED',
    CANCELLED = 'CANCELLED'
}

export interface OrderItem {
    productId: string;
    productName: string;
    quantity: number;
    price: number;
}

export interface Order {
    id: string;
    customerName: string;
    date: string;
    status: OrderStatus;
    total: number;
    items: OrderItem[];
}

export interface OrderItemRequest {
    productId: string;
    quantity: number;
}

export interface OrderRequest {
    items: OrderItemRequest[];
}

export interface UpdateOrderStatusRequest {
    status: OrderStatus;
}
