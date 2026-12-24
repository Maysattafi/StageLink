
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { LoginRequest } from '../../models/auth.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  email = '';
  password = '';

  errorMessage = '';
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  login(): void {

    this.errorMessage = '';

    if (!this.email || !this.password) {
      this.errorMessage = 'Please enter your email and password.';
      return;
    }

    const data: LoginRequest = {
      email: this.email,
      password: this.password
    };

    this.isLoading = true;

    this.authService.login(data).subscribe({

      next: (response) => {

        // Save authentication information
        localStorage.setItem('token', response.token);
        localStorage.setItem('user', JSON.stringify(response));

        this.isLoading = false;

        // Redirect according to user role
        if (response.role === 'STUDENT') {
          this.router.navigate(['/student-dashboard']);
        }
        else if (response.role === 'COMPANY') {
          this.router.navigate(['/company-dashboard']);
        }
        else if (response.role === 'ADMIN') {
          this.router.navigate(['/admin-dashboard']);
        }
        else {
          this.errorMessage = 'Unknown user role.';
        }
      },

      error: (error) => {

        this.isLoading = false;

        this.errorMessage =
          error.error?.message || 'Invalid email or password.';
      }

    });
  }
}
