import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartType } from 'chart.js';
import { DashboardService } from '../../services/dashboard.service';
import { KeyMetrics, SalesData, TopProduct } from '../../models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  periods = ['daily', 'weekly', 'monthly', 'yearly'] as const;
  selectedPeriod = signal<'daily' | 'weekly' | 'monthly' | 'yearly'>('monthly');

  metrics = signal<KeyMetrics | null>(null);
  salesData = signal<SalesData[]>([]);
  topProducts = signal<TopProduct[]>([]);

  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          callback: (value) => '₹' + this.formatNumber(Number(value))
        }
      }
    },
    elements: {
      line: {
        tension: 0.4
      }
    }
  };

  chartData = computed(() => {
    const data = this.salesData();
    if (!data.length) return null;

    return {
      labels: data.map(d => d.period),
      datasets: [{
        data: data.map(d => d.revenue),
        borderColor: '#0d9488',
        backgroundColor: 'rgba(13, 148, 136, 0.1)',
        fill: true,
        pointBackgroundColor: '#0d9488',
        pointBorderColor: '#fff',
        pointBorderWidth: 2,
        pointRadius: 5
      }]
    };
  });

  constructor() { }

  private dashboardService = inject(DashboardService);

  ngOnInit(): void {
    this.loadMetrics();
    this.loadSalesData();
    this.loadTopProducts();
  }

  loadMetrics(): void {
    this.dashboardService.getMetrics().subscribe({
      next: (data) => this.metrics.set(data),
      error: (err) => console.error('Failed to load metrics:', err)
    });
  }

  loadSalesData(): void {
    this.dashboardService.getSalesData(this.selectedPeriod()).subscribe({
      next: (data) => this.salesData.set(data),
      error: (err) => console.error('Failed to load sales data:', err)
    });
  }

  loadTopProducts(): void {
    this.dashboardService.getTopProducts().subscribe({
      next: (data) => this.topProducts.set(data),
      error: (err) => console.error('Failed to load top products:', err)
    });
  }

  selectPeriod(period: 'daily' | 'weekly' | 'monthly' | 'yearly'): void {
    this.selectedPeriod.set(period);
    this.loadSalesData();
  }

  formatNumber(num: number): string {
    if (num >= 10000000) {
      return (num / 10000000).toFixed(2) + ' Cr';
    } else if (num >= 100000) {
      return (num / 100000).toFixed(2) + ' L';
    } else if (num >= 1000) {
      return num.toLocaleString('en-IN');
    }
    return num.toString();
  }

  getAvatarColor(index: number): string {
    const colors = ['#0d9488', '#0891b2', '#f59e0b', '#8b5cf6', '#ec4899'];
    return colors[index % colors.length];
  }
}
