
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService, AdminUser } from '../../services/admin.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.css'
})
export class AdminDashboardComponent implements OnInit {

  users: AdminUser[] = [];

  loading = true;
  errorMessage = '';
  successMessage = '';

  processingUserId: number | null = null;

  constructor(private adminService: AdminService) {}

  ngOnInit(): void {
    const user = JSON.parse(localStorage.getItem('user') || '{}');

    if (user.role !== 'ADMIN') {
      this.errorMessage = 'Access denied. Administrator account required.';
      this.loading = false;
      return;
    }

    this.loadUsers();
  }

  loadUsers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.loading = false;
      },
      error: (error) => {
        console.error(error);
        this.errorMessage = 'Unable to load users.';
        this.loading = false;
      }
    });
  }

  toggleStatus(user: AdminUser): void {
    const newStatus = !user.enabled;

    this.processingUserId = user.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.updateUserStatus(
      user.role,
      user.id,
      newStatus
    ).subscribe({
      next: () => {
        user.enabled = newStatus;

        this.successMessage = newStatus
          ? 'Account activated successfully.'
          : 'Account deactivated successfully.';

        this.processingUserId = null;
      },
      error: (error) => {
        console.error(error);
        this.errorMessage = 'Unable to update account status.';
        this.processingUserId = null;
      }
    });
  }
  get studentCount(): number {
    return this.users.filter(user => user.role === 'STUDENT').length;
  }

  get companyCount(): number {
    return this.users.filter(user => user.role === 'COMPANY').length;
  }

  deleteUser(user: AdminUser): void {
    if (user.role === 'ADMIN') {
      return;
    }

    const confirmed = confirm(
      `Are you sure you want to delete ${user.name}'s account?`
    );

    if (!confirmed) {
      return;
    }

    this.processingUserId = user.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deleteUser(user.role, user.id).subscribe({
      next: () => {
        this.users = this.users.filter(
          existingUser => existingUser.id !== user.id ||
            existingUser.role !== user.role
        );

        this.successMessage = 'User deleted successfully.';
        this.processingUserId = null;
      },
      error: (error) => {
        console.error(error);
        this.errorMessage =
          error.status === 409
            ? 'This user cannot be deleted because they have related records.'
            : 'Unable to delete this user.';

        this.processingUserId = null;
      }
    });
  }
}
