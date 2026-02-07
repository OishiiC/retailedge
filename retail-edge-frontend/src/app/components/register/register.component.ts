import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  name = '';
  email = '';
  password = '';

  loading = signal(false);
  nameError = signal<string | null>(null);
  emailError = signal<string | null>(null);
  passwordError = signal<string | null>(null);
  apiError = signal<string | null>(null);

  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  onSubmit(): void {
    this.nameError.set(null);
    this.emailError.set(null);
    this.passwordError.set(null);
    this.apiError.set(null);

    // Validation
    if (!this.name || this.name.trim().length < 2) {
      this.nameError.set('Please enter your full name');
      return;
    }
    if (!this.email) {
      this.emailError.set('Email is required');
      return;
    }
    if (!this.email.includes('@')) {
      this.emailError.set('Please enter a valid email');
      return;
    }
    if (!this.password || this.password.length < 6) {
      this.passwordError.set('Password must be at least 6 characters');
      return;
    }

    this.loading.set(true);

    this.authService.register({ name: this.name, email: this.email, password: this.password }).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/products']);
      },
      error: (err) => {
        this.loading.set(false);
        this.apiError.set(err.error?.message || 'Failed to create account');
      }
    });
  }
}
