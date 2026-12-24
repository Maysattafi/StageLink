
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  Router,
  RouterLink,
  RouterLinkActive,
  NavigationEnd
} from '@angular/router';
import { filter } from 'rxjs';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit {

  role: string | null = null;
  userName = '';

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.loadUser();

    // Refresh the navbar after navigation,
    // including after login.
    this.router.events
      .pipe(
        filter(event => event instanceof NavigationEnd)
      )
      .subscribe(() => {
        this.loadUser();
      });
  }

  loadUser(): void {
    const userString = localStorage.getItem('user');

    if (!userString) {
      this.role = null;
      this.userName = '';
      return;
    }

    try {
      const user = JSON.parse(userString);
      this.role = user.role;
      this.userName = user.name || '';

    } catch {
      this.role = null;
      this.userName = '';
    }
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    this.role = null;
    this.userName = '';

    this.router.navigate(['/login']);
  }
}
