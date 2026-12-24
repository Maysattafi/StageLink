
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { OfferService } from '../../services/offer.service';
import { ApplicationService } from '../../services/application.service';
import { Offer } from '../../models/offer.model';

@Component({
  selector: 'app-apply-offer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './apply-offer.component.html',
  styleUrl: './apply-offer.component.css'
})
export class ApplyOfferComponent implements OnInit {

  offerId!: number;
  offer: Offer | null = null;

  coverLetter = '';

  isLoading = true;
  isSubmitting = false;

  errorMessage = '';
  successMessage = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private offerService: OfferService,
    private applicationService: ApplicationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    const user = localStorage.getItem('user');

    if (!user) {
      this.router.navigate(['/login']);
      return;
    }

    try {
      if (JSON.parse(user).role !== 'STUDENT') {
        this.router.navigate(['/login']);
        return;
      }
    } catch {
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      this.router.navigate(['/login']);
      return;
    }

    this.offerId = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isInteger(this.offerId) || this.offerId <= 0) {
      this.errorMessage = 'Invalid internship offer.';
      this.isLoading = false;
      this.cdr.markForCheck();
      return;
    }

    this.loadOffer();
  }

  // Load internship details
  loadOffer(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.offerService.getOfferById(this.offerId).subscribe({

      next: (offer) => {

        this.offer = offer;
        this.isLoading = false;

        this.cdr.markForCheck();
      },

      error: (error) => {

        console.error('Error loading offer:', error);

        this.errorMessage = 'Unable to load this internship offer.';
        this.isLoading = false;

        this.cdr.markForCheck();
      }

    });
  }

  // Submit application
  submitApplication(): void {

    this.errorMessage = '';
    this.successMessage = '';

    if (!this.offer) {
      this.errorMessage = 'Internship offer not found.';
      return;
    }

    const applicationData = {
      offerId: this.offerId,
      coverLetter: this.coverLetter.trim()
    };

    this.isSubmitting = true;

    this.applicationService.apply(applicationData).subscribe({

      next: () => {

        this.isSubmitting = false;
        this.successMessage = 'Your application was submitted successfully!';

        this.cdr.markForCheck();

        setTimeout(() => {
          this.router.navigate(['/offers']);
        }, 1500);

      },

      error: (error) => {

        console.error('Error submitting application:', error);

        this.isSubmitting = false;

        this.errorMessage =
          error.error?.message || 'Unable to submit your application.';

        this.cdr.markForCheck();
      }

    });
  }

  // Cancel and return to offers
  cancel(): void {
    this.router.navigate(['/offers']);
  }

}
