
import { inject } from '@angular/core';
import {
  CanActivateFn,
  Router
} from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {

  const router = inject(Router);

  const token = localStorage.getItem('token');

  if (!token) {
    return router.createUrlTree(['/login']);
  }

  return true;
};

export const roleGuard = (requiredRole: string): CanActivateFn => {

  return (route, state) => {

    const router = inject(Router);

    const userString = localStorage.getItem('user');

    if (!userString) {
      return router.createUrlTree(['/login']);
    }

    try {
      const user = JSON.parse(userString);

      if (user.role !== requiredRole) {
        return router.createUrlTree(['/login']);
      }

      return true;

    } catch {
      localStorage.removeItem('user');
      localStorage.removeItem('token');

      return router.createUrlTree(['/login']);
    }
  };
};
