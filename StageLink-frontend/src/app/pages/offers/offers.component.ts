
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { OfferService } from '../../services/offer.service';
import { Offer } from '../../models/offer.model';

@Component({
  selector: 'app-offers',
  standalone: true,
  templateUrl: './offers.component.html',
  styleUrl: './offers.component.css',
  imports: [CommonModule, RouterLink]
})
export class OffersComponent implements OnInit {

  // List of internship offers
  offers: Offer[] = [];

  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalPages = 0;
  totalElements = 0;

  // Loading and error states
  loading = false;
  errorMessage = '';

  constructor(
    private offerService: OfferService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadOffers();
  }

  // Load internship offers from the backend
  loadOffers(): void {

    this.loading = true;
    this.errorMessage = '';

    this.offerService.getAllOffers(
      this.currentPage,
      this.pageSize
    ).subscribe({

      // If the request succeeds
      next: (response) => {

        this.offers = response.content;
        this.totalPages = response.totalPages;
        this.totalElements = response.totalElements;

        this.loading = false;

        // Notify Angular that the template needs updating
        this.cdr.markForCheck();
      },

      // If the request fails
      error: (error) => {

        console.error('Unable to load offers:', error);

        this.errorMessage = 'Unable to load internship offers.';
        this.loading = false;

        this.cdr.markForCheck();
      }

    });
  }

  // Go to the next page
  nextPage(): void {

    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadOffers();
    }

  }

  // Go to the previous page
  previousPage(): void {

    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadOffers();
    }

  }

}
