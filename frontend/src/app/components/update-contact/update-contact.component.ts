import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-update-contact',
  templateUrl: './update-contact.component.html',
  styleUrls: ['./update-contact.component.css']
})
export class UpdateContactComponent implements OnInit {
  email: string = '';
  phone: string = '';
  address: string = '';
  city: string = '';
  state: string = '';
  zipCode: string = '';
  error: string = '';
  success: string = '';
  loading: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private http: HttpClient
  ) { }

  ngOnInit() {
    if (!this.authService.isAuthenticated() || !this.authService.isCustomer()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadProfile();
  }

  loadProfile() {
    this.loading = true;
    this.http.get('http://localhost:8080/api/customer/profile').subscribe({
      next: (response: any) => {
        this.loading = false;
        this.email = response.email || '';
        this.phone = response.phone || '';
        this.address = response.address || '';
        this.city = response.city || '';
        this.state = response.state || '';
        this.zipCode = response.zipCode || '';
      },
      error: (error) => {
        this.loading = false;
        this.error = 'Failed to load profile data';
      }
    });
  }

  onSubmit() {
    this.error = '';
    this.success = '';
    this.loading = true;

    const updateData = {
      email: this.email,
      phone: this.phone,
      address: this.address,
      city: this.city,
      state: this.state,
      zipCode: this.zipCode
    };

    this.http.put('http://localhost:8080/api/customer/update-contact', updateData).subscribe({
      next: (response: any) => {
        this.loading = false;
        this.success = 'Contact details updated successfully!';
        // Update the form with the response
        this.email = response.email || '';
        this.phone = response.phone || '';
        this.address = response.address || '';
        this.city = response.city || '';
        this.state = response.state || '';
        this.zipCode = response.zipCode || '';
      },
      error: (error) => {
        this.loading = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Failed to update contact details';
        } else {
          this.error = 'Failed to update contact details';
        }
      }
    });
  }

  goBack() {
    this.router.navigate(['/customer/dashboard']);
  }
}

