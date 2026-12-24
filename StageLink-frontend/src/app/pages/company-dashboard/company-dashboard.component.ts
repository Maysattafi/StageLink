
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-company-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './company-dashboard.component.html',
  styleUrl: './company-dashboard.component.css'
})
export class CompanyDashboardComponent implements OnInit {

  companyName = '';
  companyEmail = '';

  constructor(private router: Router) {}

  ngOnInit(): void {

    // Retrieve logged-in user
    const userData = localStorage.getItem('user');

    if (!userData) {
      this.router.navigate(['/login']);
      return;
    }

    const user = JSON.parse(userData);

    // Only companies can access this dashboard
    if (user.role !== 'COMPANY') {
      this.router.navigate(['/login']);
      return;
    }

    this.companyName = user.name;
    this.companyEmail = user.email;
  }

  logout(): void {

    // Remove authentication information
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    this.router.navigate(['/login']);
  }
}
