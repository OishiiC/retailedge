import { Component, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CartService } from '../../services/cart.service';
import { OrderService } from '../../services/order.service';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css']
})
export class PaymentComponent {
  private cartService = inject(CartService);
  private orderService = inject(OrderService);
  private router = inject(Router);

  cardNumber = '';
  expiryDate = '';
  cvv = '';
  cardholderName = '';

  processing = signal(false);
  error = signal<string | null>(null);
  orderPlaced = signal(false);

  items = this.cartService.items;
  total = this.cartService.total;

  processPayment(): void {
    this.error.set(null);

    // Basic validation
    if (!this.cardNumber || !this.expiryDate || !this.cvv || !this.cardholderName) {
      this.error.set('Please fill in all payment details');
      return;
    }

    this.processing.set(true);

    // Simulate payment processing delay
    setTimeout(() => {
      // Create order request
      const orderItems = this.items().map(item => ({
        productId: item.product.id,
        quantity: item.quantity
      }));

      this.orderService.placeOrder({ items: orderItems }).subscribe({
        next: () => {
          this.processing.set(false);
          this.orderPlaced.set(true);
          this.cartService.clearCart();
        },
        error: (err) => {
          this.processing.set(false);
          this.error.set(err.error?.message || 'Failed to place order');
        }
      });
    }, 2000);
  }

  continueShopping(): void {
    this.router.navigate(['/products']);
  }
}
