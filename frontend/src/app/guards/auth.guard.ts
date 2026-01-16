import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return false;
    }
    
    const role = this.authService.getRole();
    const currentPath = window.location.pathname;
    
    // Check if user is trying to access admin route
    if (currentPath.includes('/admin')) {
      if (role === 'ADMIN') {
        return true;
      } else {
        // Customer trying to access admin route - redirect to customer dashboard
        this.router.navigate(['/customer/dashboard']);
        return false;
      }
    }
    
    // Check if user is trying to access customer route
    if (currentPath.includes('/customer')) {
      if (role === 'CUSTOMER') {
        return true;
      } else {
        // Admin trying to access customer route - redirect to admin dashboard
        this.router.navigate(['/admin/dashboard']);
        return false;
      }
    }
    
    return true;
  }
}

