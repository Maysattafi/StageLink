
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { RegisterRequest } from '../../models/auth.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {

  // Selected account type
  role: 'STUDENT' | 'COMPANY' = 'STUDENT';

  // Student information
  firstName = '';
  lastName = '';
  university = '';
  fieldOfStudy = '';

  // Company information
  companyName = '';
  description = '';
  address = '';

  // Common information
  email = '';
  password = '';

  // Form state
  errorMessage = '';
  successMessage = '';
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  register(): void {

    this.errorMessage = '';
    this.successMessage = '';

    // Basic validation
    if (!this.email || !this.password) {
      this.errorMessage = 'Email and password are required.';
      return;
    }

    if (this.password.length < 8) {
      this.errorMessage = 'Password must contain at least 8 characters.';
      return;
    }

    let request: RegisterRequest;

    if (this.role === 'STUDENT') {

      if (!this.firstName || !this.lastName) {
        this.errorMessage = 'First name and last name are required.';
        return;
      }

      request = {
        firstName: this.firstName,
        lastName: this.lastName,
        email: this.email,
        password: this.password,
        university: this.university,
        fieldOfStudy: this.fieldOfStudy
      };

    } else {

      if (!this.companyName) {
        this.errorMessage = 'Company name is required.';
        return;
      }

      request = {
        companyName: this.companyName,
        email: this.email,
        password: this.password,
        description: this.description,
        address: this.address
      };
    }

    this.isLoading = true;

    const registrationRequest =
      this.role === 'STUDENT'
        ? this.authService.registerStudent(request)
        : this.authService.registerCompany(request);

    registrationRequest.subscribe({

      next: (response) => {

        localStorage.setItem('token', response.token);
        localStorage.setItem('user', JSON.stringify(response));

        this.isLoading = false;
        this.successMessage = 'Account created successfully!';

        if (response.role === 'STUDENT') {
          this.router.navigate(['/student-dashboard']);
        } else {
          this.router.navigate(['/company-dashboard']);
        }
      },

      error: (error) => {

        this.isLoading = false;

        this.errorMessage =
          error.error?.message ||
          'Registration failed. Please try again.';
      }

    });
  }
}
