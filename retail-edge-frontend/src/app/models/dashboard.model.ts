export interface KeyMetrics {
    totalRevenue: number;
    totalOrders: number;
    newCustomers: number;
}

export interface SalesData {
    period: string;
    revenue: number;
}

export interface TopProduct {
    productId: string;
    productName: string;
    unitsSold: number;

}
