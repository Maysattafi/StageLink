
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';

import { ApplicationService } from '../../services/application.service';
import { ApplicationResponse } from '../../models/application.model';

@Component({
  selector: 'app-company-applications',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './company-applications.component.html',
  styleUrl: './company-applications.component.css'
})
export class CompanyApplicationsComponent implements OnInit {

  // Applications received by the company
  applications: ApplicationResponse[] = [];

  // Loading and messages
  loading = true;
  errorMessage = '';
  successMessage = '';

  // ID of the application currently being processed
  processingApplicationId: number | null = null;

  constructor(
    private applicationService: ApplicationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    const userString = localStorage.getItem('user');

    if (!userString) {
      this.errorMessage = 'Access denied. Company account required.';
      this.loading = false;
      this.cdr.markForCheck();
      return;
    }

    try {
      const user = JSON.parse(userString);

      if (user.role !== 'COMPANY') {
        this.errorMessage = 'Access denied. Company account required.';
        this.loading = false;
        this.cdr.markForCheck();
        return;
      }

    } catch {
      localStorage.removeItem('user');
      localStorage.removeItem('token');

      this.errorMessage = 'Invalid user session. Please log in again.';
      this.loading = false;
      this.cdr.markForCheck();
      return;
    }

    this.loadApplications();
  }

  // Load applications received by the company
  loadApplications(): void {

    this.loading = true;
    this.errorMessage = '';

    this.applicationService.getCompanyApplications().subscribe({

      next: (data) => {

        this.applications = data;
        this.loading = false;

        this.cdr.markForCheck();
      },

      error: (error) => {

        console.error('Error loading company applications:', error);

        this.errorMessage = 'Unable to load applications.';
        this.loading = false;

        this.cdr.markForCheck();
      }

    });
  }

  // Accept or reject an application
  updateStatus(
    application: ApplicationResponse,
    status: 'ACCEPTED' | 'REJECTED'
  ): void {

    this.processingApplicationId = application.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.applicationService
      .updateApplicationStatus(application.id, status)
      .subscribe({

        next: (updatedApplication) => {

          this.applications = this.applications.map(app =>
            app.id === updatedApplication.id
              ? updatedApplication
              : app
          );

          this.successMessage =
            status === 'ACCEPTED'
              ? 'Application accepted successfully.'
              : 'Application rejected successfully.';

          this.processingApplicationId = null;

          this.cdr.markForCheck();
        },

        error: (error) => {

          console.error('Error updating application status:', error);

          this.errorMessage =
            error.error?.message || 'Unable to update application status.';

          this.processingApplicationId = null;

          this.cdr.markForCheck();
        }

      });
  }

}
