
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { OfferService } from '../../services/offer.service';

@Component({
  selector: 'app-create-offer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-offer.component.html',
  styleUrl: './create-offer.component.css'
})
export class CreateOfferComponent {

  title = '';
  description = '';
  location = '';
  category = '';
  duration = '';
  type = '';

  isLoading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private offerService: OfferService,
    private router: Router
  ) {}

  createOffer(): void {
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

    this.isLoading = true;

    this.offerService.createOffer(offerData).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = 'Internship offer published successfully!';

        setTimeout(() => {
          this.router.navigate(['/company-dashboard']);
        }, 1000);
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Error creating offer:', error);
        this.errorMessage =
          error.error?.message || 'Unable to publish the offer.';
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/company-dashboard']);
  }
}
