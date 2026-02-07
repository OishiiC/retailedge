import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';

  loading = signal(false);
  emailError = signal<string | null>(null);
  passwordError = signal<string | null>(null);
  apiError = signal<string | null>(null);

  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  onSubmit(): void {
    this.emailError.set(null);
    this.passwordError.set(null);
    this.apiError.set(null);

    // Validation
    if (!this.email) {
      this.emailError.set('Email is required');
      return;
    }
    if (!this.email.includes('@')) {
      this.emailError.set('Please enter a valid email');
      return;
    }
    if (!this.password) {
      this.passwordError.set('Password is required');
      return;
    }

    this.loading.set(true);

    this.authService.login({ email: this.email, password: this.password }).subscribe({
      next: () => {
        this.loading.set(false);
        if (this.authService.isAdmin()) {
          this.router.navigate(['/dashboard']);
        } else {
          this.router.navigate(['/products']);
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.apiError.set(err.error?.message || 'Invalid email or password');
      }
    });
  }
}
