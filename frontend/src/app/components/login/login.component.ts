import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  username: string = '';
  password: string = '';
  error: string = '';
  loading: boolean = false;

  constructor(private authService: AuthService, private router: Router) { }

  ngOnInit() {
    // Reset form state when component loads
    this.username = '';
    this.password = '';
    this.error = '';
    this.loading = false;
  }

  navigateToRegister(event?: Event) {
    if (event) {
      event.preventDefault();
    }
    this.router.navigate(['/register']);
  }

  onSubmit() {
    this.error = '';
    
    if (!this.username || !this.password) {
      this.error = 'Please fill in all fields';
      return;
    }

    this.loading = true;
    this.authService.login(this.username, this.password).subscribe({
      next: (response) => {
        this.loading = false;
        if (response && response.token) {
          const role = response.role;
          // Use setTimeout to ensure state is updated before navigation
          setTimeout(() => {
            if (role === 'ADMIN') {
              this.router.navigate(['/admin/dashboard']);
            } else if (role === 'CUSTOMER') {
              this.router.navigate(['/customer/dashboard']);
            } else {
              this.error = 'Invalid role in response';
            }
          }, 50);
        } else {
          this.error = 'Login failed: Invalid response from server';
        }
      },
      error: (error) => {
        this.loading = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Login failed. Please try again.';
        } else {
          this.error = 'Login failed. Please try again.';
        }
      }
    });
  }
}

