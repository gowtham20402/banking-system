import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';

interface Customer {
  id: number;
  username: string;
  email: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  zipCode: string;
  dateOfBirth: string;
  accountNumber: string;
  accountType: string;
}

interface RefundTransaction {
  id: number;
  transactionId: string;
  accountNumber: string;
  transactionType: string;
  status: string;
  amount: string;
  transactionDate: string;
  description: string;
  reason: string;
  originalTransactionId: string;
  createdAt: string;
}

interface Rating {
  id: number;
  username: string;
  rating: number;
  review: string;
  createdAt: string;
}

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  username: string = '';
  customers: Customer[] = [];
  refundTransactions: RefundTransaction[] = [];
  ratings: Rating[] = [];
  loading: boolean = false;
  loadingTransactions: boolean = false;
  loadingRatings: boolean = false;
  error: string = '';
  showRefundTransactions: boolean = false;
  showRatings: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private http: HttpClient
  ) { }

  ngOnInit() {
    this.username = this.authService.getUsername() || '';
    this.loadCustomers();
    this.loadRefundTransactions();
  }

  loadCustomers() {
    this.loading = true;
    this.error = '';
    this.http.get<Customer[]>('http://localhost:8080/api/admin/customers').subscribe({
      next: (response) => {
        this.loading = false;
        this.customers = response;
      },
      error: (error) => {
        this.loading = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Failed to load customers';
        } else {
          this.error = 'Failed to load customers';
        }
      }
    });
  }

  loadRefundTransactions() {
    this.loadingTransactions = true;
    this.http.get<RefundTransaction[]>('http://localhost:8080/api/admin/refund-transactions').subscribe({
      next: (response) => {
        this.loadingTransactions = false;
        this.refundTransactions = response;
      },
      error: (error) => {
        this.loadingTransactions = false;
        this.refundTransactions = [];
      }
    });
  }

  toggleRefundTransactions() {
    this.showRefundTransactions = !this.showRefundTransactions;
    this.showRatings = false;
    if (this.showRefundTransactions && this.refundTransactions.length === 0) {
      this.loadRefundTransactions();
    }
  }

  toggleRatings() {
    this.showRatings = !this.showRatings;
    this.showRefundTransactions = false;
    if (this.showRatings && this.ratings.length === 0) {
      this.loadRatings();
    }
  }

  loadRatings() {
    this.loadingRatings = true;
    this.http.get<Rating[]>('http://localhost:8080/api/admin/ratings').subscribe({
      next: (response) => {
        this.loadingRatings = false;
        this.ratings = response;
      },
      error: (error) => {
        this.loadingRatings = false;
        this.ratings = [];
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}

