export interface InventoryItem {
    productId: string;
    productName: string;
    stock: number;
    lowStockThreshold: number;
}

export interface UpdateThresholdRequest {
    threshold: number;
}
