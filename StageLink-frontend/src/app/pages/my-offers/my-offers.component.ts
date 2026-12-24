
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

import { OfferService } from '../../services/offer.service';
import { Offer } from '../../models/offer.model';

@Component({
  selector: 'app-my-offers',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './my-offers.component.html',
  styleUrl: './my-offers.component.css'
})
export class MyOffersComponent implements OnInit {

  // Company's offers
  offers: Offer[] = [];

  // Loading and messages
  isLoading = true;
  errorMessage = '';
  successMessage = '';

  // ID of the offer currently being deleted
  deletingOfferId: number | null = null;

  constructor(
    private offerService: OfferService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    const user = localStorage.getItem('user');

    if (!user) {
      this.router.navigate(['/login']);
      return;
    }

    try {
      const currentUser = JSON.parse(user);

      if (currentUser.role !== 'COMPANY') {
        this.router.navigate(['/login']);
        return;
      }

    } catch {
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      this.router.navigate(['/login']);
      return;
    }

    this.loadMyOffers();
  }

  // Load offers belonging to the logged-in company
  loadMyOffers(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.offerService.getMyOffers().subscribe({

      next: (offers) => {

        this.offers = offers;
        this.isLoading = false;

        this.cdr.markForCheck();
      },

      error: (error) => {

        console.error('Error loading company offers:', error);

        this.errorMessage = 'Unable to load your offers.';
        this.isLoading = false;

        this.cdr.markForCheck();
      }

    });
  }

  // Delete an offer
  deleteOffer(offer: Offer): void {

    const confirmed = window.confirm(
      `Are you sure you want to delete "${offer.title}"?`
    );

    if (!confirmed) {
      return;
    }

    this.deletingOfferId = offer.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.offerService.deleteOffer(offer.id).subscribe({

      next: () => {

        this.offers = this.offers.filter(
          existingOffer => existingOffer.id !== offer.id
        );

        this.deletingOfferId = null;
        this.successMessage = 'Offer deleted successfully.';

        this.cdr.markForCheck();
      },

      error: (error) => {

        console.error('Error deleting offer:', error);

        this.deletingOfferId = null;

        this.errorMessage =
          error.error?.message || 'Unable to delete this offer.';

        this.cdr.markForCheck();
      }

    });
  }

}
