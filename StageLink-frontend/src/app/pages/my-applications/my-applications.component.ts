
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

import { ApplicationService } from '../../services/application.service';
import { ApplicationResponse } from '../../models/application.model';

@Component({
  selector: 'app-my-applications',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './my-applications.component.html',
  styleUrl: './my-applications.component.css'
})
export class MyApplicationsComponent implements OnInit {

  // Student's applications
  applications: ApplicationResponse[] = [];

  // Loading and error states
  isLoading = true;
  errorMessage = '';

  constructor(
    private applicationService: ApplicationService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    // Check logged-in user
    const user = localStorage.getItem('user');

    if (!user) {
      this.router.navigate(['/login']);
      return;
    }

    try {
      const parsedUser = JSON.parse(user);

      if (parsedUser.role !== 'STUDENT') {
        this.router.navigate(['/login']);
        return;
      }

    } catch {
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      this.router.navigate(['/login']);
      return;
    }

    this.loadApplications();
  }

  // Load applications from backend
  loadApplications(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.applicationService.getMyApplications().subscribe({

      // Successful response
      next: (response) => {

        this.applications = response;
        this.isLoading = false;

        this.cdr.markForCheck();
      },

      // Failed response
      error: (error) => {

        console.error('Error loading applications:', error);

        this.errorMessage = 'Unable to load your applications.';
        this.isLoading = false;

        this.cdr.markForCheck();
      }

    });
  }

}
