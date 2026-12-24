
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './student-dashboard.component.html',
  styleUrl: './student-dashboard.component.css'
})
export class StudentDashboardComponent implements OnInit {

  userName = '';
  userEmail = '';

  constructor(private router: Router) {}

  ngOnInit(): void {

    // Retrieve the logged-in user
    const userData = localStorage.getItem('user');

    if (!userData) {
      this.router.navigate(['/login']);
      return;
    }

    const user = JSON.parse(userData);

    // Only students can access this dashboard
    if (user.role !== 'STUDENT') {
      this.router.navigate(['/login']);
      return;
    }

    this.userName = user.name;
    this.userEmail = user.email;
  }

  logout(): void {

    // Remove authentication information
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    // Return to login page
    this.router.navigate(['/login']);
  }
}
