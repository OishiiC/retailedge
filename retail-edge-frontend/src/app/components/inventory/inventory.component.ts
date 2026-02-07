import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InventoryService } from '../../services/inventory.service';
import { InventoryItem } from '../../models';

@Component({
  selector: 'app-inventory',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './inventory.component.html',
  styleUrls: ['./inventory.component.css']
})
export class InventoryComponent implements OnInit {
  inventory = signal<InventoryItem[]>([]);
  editingItem = signal<InventoryItem | null>(null);
  newThreshold = 0;
  saving = signal(false);

  constructor(private inventoryService: InventoryService) { }

  ngOnInit(): void {
    this.loadInventory();
  }

  loadInventory(): void {
    this.inventoryService.getInventory().subscribe({
      next: (data) => this.inventory.set(data),
      error: (err) => console.error('Failed to load inventory:', err)
    });
  }

  getStockColor(item: InventoryItem): string {
    const ratio = item.stock / (item.lowStockThreshold * 3);
    if (ratio <= 0.33) return '#ef4444'; // red
    if (ratio <= 0.66) return '#f59e0b'; // yellow
    return '#22c55e'; // green
  }

  getStrokeDasharray(item: InventoryItem): string {
    const circumference = 2 * Math.PI * 40; // ~251.3
    const maxStock = item.lowStockThreshold * 3;
    const percentage = Math.min(item.stock / maxStock, 1);
    const filled = circumference * percentage;
    return `${filled} ${circumference}`;
  }

  getStatusClass(item: InventoryItem): string {
    return item.stock <= item.lowStockThreshold ? 'badge-warning' : 'badge-success';
  }

  openEditModal(item: InventoryItem): void {
    this.editingItem.set(item);
    this.newThreshold = item.lowStockThreshold;
  }

  closeModal(): void {
    this.editingItem.set(null);
  }

  saveThreshold(): void {
    const item = this.editingItem();
    if (!item) return;

    this.saving.set(true);
    this.inventoryService.updateThreshold(item.productId, { threshold: this.newThreshold }).subscribe({
      next: () => {
        this.saving.set(false);
        this.closeModal();
        this.loadInventory();
      },
      error: (err) => {
        this.saving.set(false);
        console.error('Failed to update threshold:', err);
      }
    });
  }
}
