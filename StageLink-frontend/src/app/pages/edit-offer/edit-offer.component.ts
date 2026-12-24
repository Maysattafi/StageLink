
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { OfferService } from '../../services/offer.service';
import { Offer } from '../../models/offer.model';

@Component({
  selector: 'app-edit-offer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './edit-offer.component.html',
  styleUrl: './edit-offer.component.css'
})
export class EditOfferComponent implements OnInit {

  offerId!: number;

  title = '';
  description = '';
  location = '';
  category = '';
  duration = '';
  type = '';

  isLoading = true;
  isSaving = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private offerService: OfferService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = localStorage.getItem('user');

    if (!user || JSON.parse(user).role !== 'COMPANY') {
      this.router.navigate(['/login']);
      return;
    }

    this.offerId = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isInteger(this.offerId) || this.offerId <= 0) {
      this.errorMessage = 'Invalid offer ID.';
      this.isLoading = false;
      return;
    }

    this.loadOffer();
  }

  loadOffer(): void {
    this.offerService.getOfferById(this.offerId).subscribe({
      next: (offer: Offer) => {
        this.title = offer.title;
        this.description = offer.description;
        this.location = offer.location;
        this.category = offer.category;
        this.duration = offer.duration;
        this.type = offer.type;

        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading offer:', error);
        this.errorMessage = 'Unable to load this offer.';
        this.isLoading = false;
      }
    });
  }

  updateOffer(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (
      !this.title.trim() ||
      !this.description.trim() ||
      !this.location.trim() ||
      !this.category ||
      !this.duration.trim() ||
      !this.type
    ) {
      this.errorMessage = 'Please complete all fields.';
      return;
    }

    const offerData = {
      title: this.title.trim(),
      description: this.description.trim(),
      location: this.location.trim(),
      category: this.category,
      duration: this.duration.trim(),
      type: this.type
    };

    this.isSaving = true;

    this.offerService.updateOffer(this.offerId, offerData).subscribe({
      next: () => {
        this.isSaving = false;
        this.successMessage = 'Offer updated successfully!';

        setTimeout(() => {
          this.router.navigate(['/my-offers']);
        }, 1000);
      },
      error: (error) => {
        console.error('Error updating offer:', error);
        this.isSaving = false;
        this.errorMessage =
          error.error?.message || 'Unable to update this offer.';
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/my-offers']);
  }
}
