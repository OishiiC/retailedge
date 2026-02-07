import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';
import { Product, ProductRequest } from '../../models';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit {
  private productService = inject(ProductService);
  private cartService = inject(CartService);
  private authService = inject(AuthService);

  products = signal<Product[]>([]);
  searchTerm = '';
  selectedCategory = '';

  showModal = signal(false);
  editingProduct = signal<Product | null>(null);
  saving = signal(false);
  imagePreviewError = signal(false);

  formData: ProductRequest = {
    name: '',
    category: '',
    price: 0,
    stock: 0,
    lowStockThreshold: 10,
    imageUrl: ''
  };

  isAdmin = this.authService.isAdmin;

  categories = computed(() => {
    const cats = new Set(this.products().map(p => p.category));
    return Array.from(cats);
  });

  filteredProducts = computed(() => {
    let result = this.products();

    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      result = result.filter(p =>
        p.name.toLowerCase().includes(term) ||
        p.category.toLowerCase().includes(term)
      );
    }

    if (this.selectedCategory) {
      result = result.filter(p => p.category === this.selectedCategory);
    }

    return result;
  });

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.productService.getProducts().subscribe({
      next: (data) => this.products.set(data),
      error: (err) => console.error('Failed to load products:', err)
    });
  }

  filterProducts(): void {
    // Trigger computed signal recalculation
    this.products.update(p => [...p]);
  }

  // Cart methods for user view
  getCartQuantity(productId: string): number {
    return this.cartService.getItemQuantity(productId);
  }

  addToCart(product: Product): void {
    this.cartService.addToCart(product);
  }

  incrementQuantity(product: Product): void {
    this.cartService.addToCart(product, 1);
  }

  decrementQuantity(product: Product): void {
    const currentQty = this.getCartQuantity(product.id);
    this.cartService.updateQuantity(product.id, currentQty - 1);
  }

  // Admin modal methods
  openAddModal(): void {
    this.editingProduct.set(null);
    this.formData = {
      name: '',
      category: '',
      price: 0,
      stock: 0,
      lowStockThreshold: 10,
      imageUrl: ''
    };
    this.showModal.set(true);
  }

  openEditModal(product: Product): void {
    this.editingProduct.set(product);
    this.formData = {
      name: product.name,
      category: product.category,
      price: product.price,
      stock: product.stock,
      lowStockThreshold: product.lowStockThreshold,
      imageUrl: product.imageUrl || ''
    };
    this.showModal.set(true);
  }

  closeModal(): void {
    this.showModal.set(false);
    this.editingProduct.set(null);
  }

  saveProduct(): void {
    this.saving.set(true);
    const editing = this.editingProduct();

    if (editing) {
      if (!editing.id) {
        this.saving.set(false);
        console.error('Product ID is missing');
        return;
      }
      this.productService.updateProduct(editing.id, this.formData).subscribe({
        next: () => {
          this.saving.set(false);
          this.closeModal();
          this.loadProducts();
        },
        error: (err) => {
          this.saving.set(false);
          console.error('Failed to update product:', err);
        }
      });
    } else {
      this.productService.createProduct(this.formData).subscribe({
        next: () => {
          this.saving.set(false);
          this.closeModal();
          this.loadProducts();
        },
        error: (err) => {
          this.saving.set(false);
          console.error('Failed to create product:', err);
        }
      });
    }
  }

  deleteProduct(product: Product): void {
    if (confirm(`Are you sure you want to delete "${product.name}"?`)) {
      this.productService.deleteProduct(product.id).subscribe({
        next: () => this.loadProducts(),
        error: (err) => console.error('Failed to delete product:', err)
      });
    }
  }

  onImageLoadError(): void {
    this.imagePreviewError.set(true);
  }

  onImageLoadSuccess(): void {
    this.imagePreviewError.set(false);
  }

  isValidImageUrl(url: string): boolean {
    if (!url) return false;
    try {
      new URL(url);
      return true;
    } catch {
      return false;
    }
  }
}
