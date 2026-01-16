import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';

interface UserProfile {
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

interface JointHolder {
  username: string;
  email: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  zipCode: string;
  dateOfBirth: string;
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

@Component({
  selector: 'app-customer-dashboard',
  templateUrl: './customer-dashboard.component.html',
  styleUrls: ['./customer-dashboard.component.css']
})
export class CustomerDashboardComponent implements OnInit {
  username: string = '';
  profile: UserProfile | null = null;
  jointHolders: JointHolder[] = [];
  refundTransactions: RefundTransaction[] = [];
  loading: boolean = false;
  error: string = '';
  success: string = '';
  showUpdateForm: boolean = false;
  showRefundTransactions: boolean = false;
  showJointHolders: boolean = false;
  showUploadDocument: boolean = false;
  showRating: boolean = false;
  
  // Update form fields
  updateEmail: string = '';
  updatePhone: string = '';
  updateAddress: string = '';
  updateCity: string = '';
  updateState: string = '';
  updateZipCode: string = '';

  // Upload document
  selectedFile: File | null = null;
  documentDescription: string = '';
  uploading: boolean = false;

  // Rating
  rating: number = 0;
  review: string = '';
  submittingRating: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private http: HttpClient
  ) { }

  ngOnInit() {
    this.username = this.authService.getUsername() || '';
    this.loadProfile();
    this.loadJointHolders();
    this.loadRefundTransactions();
  }

  loadProfile() {
    this.loading = true;
    this.http.get<UserProfile>('http://localhost:8080/api/customer/profile').subscribe({
      next: (response) => {
        this.loading = false;
        this.profile = response;
        this.updateEmail = response.email || '';
        this.updatePhone = response.phone || '';
        this.updateAddress = response.address || '';
        this.updateCity = response.city || '';
        this.updateState = response.state || '';
        this.updateZipCode = response.zipCode || '';
      },
      error: (error) => {
        this.loading = false;
        this.error = 'Failed to load profile data';
      }
    });
  }

  loadJointHolders() {
    this.http.get<JointHolder[]>('http://localhost:8080/api/customer/joint-holders').subscribe({
      next: (response) => {
        this.jointHolders = response;
      },
      error: (error) => {
        // It's okay if there are no joint holders
        this.jointHolders = [];
      }
    });
  }

  loadRefundTransactions() {
    this.http.get<RefundTransaction[]>('http://localhost:8080/api/customer/refund-transactions').subscribe({
      next: (response) => {
        this.refundTransactions = response;
      },
      error: (error) => {
        // It's okay if there are no refund transactions
        this.refundTransactions = [];
      }
    });
  }

  toggleRefundTransactions() {
    this.showRefundTransactions = !this.showRefundTransactions;
    this.showJointHolders = false;
    this.showUploadDocument = false;
    this.showRating = false;
    if (this.showRefundTransactions && this.refundTransactions.length === 0) {
      this.loadRefundTransactions();
    }
  }

  toggleJointHolders() {
    this.showJointHolders = !this.showJointHolders;
    this.showRefundTransactions = false;
    this.showUploadDocument = false;
    this.showRating = false;
  }

  toggleUploadDocument() {
    this.showUploadDocument = !this.showUploadDocument;
    this.showJointHolders = false;
    this.showRefundTransactions = false;
    this.showRating = false;
    if (!this.showUploadDocument) {
      this.selectedFile = null;
      this.documentDescription = '';
    }
  }

  onFileSelected(event: any) {
    this.selectedFile = event.target.files[0];
  }

  uploadDocument() {
    if (!this.selectedFile) {
      this.error = 'Please select a file to upload';
      return;
    }

    this.uploading = true;
    this.error = '';
    this.success = '';

    const formData = new FormData();
    formData.append('file', this.selectedFile);
    if (this.documentDescription) {
      formData.append('description', this.documentDescription);
    }

    this.http.post<any>('http://localhost:8080/api/customer/upload-document', formData).subscribe({
      next: (response) => {
        this.uploading = false;
        this.success = response.message || 'Document uploaded successfully!';
        this.selectedFile = null;
        this.documentDescription = '';
        setTimeout(() => {
          this.showUploadDocument = false;
          this.success = '';
        }, 3000);
      },
      error: (error) => {
        this.uploading = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Failed to upload document';
        } else {
          this.error = 'Failed to upload document';
        }
      }
    });
  }

  toggleRating() {
    this.showRating = !this.showRating;
    this.showJointHolders = false;
    this.showRefundTransactions = false;
    this.showUploadDocument = false;
    if (!this.showRating) {
      this.rating = 0;
      this.review = '';
    }
  }

  submitRating() {
    if (this.rating < 1 || this.rating > 5) {
      this.error = 'Please select a rating between 1 and 5';
      return;
    }

    this.submittingRating = true;
    this.error = '';
    this.success = '';

    const ratingData = {
      rating: this.rating,
      review: this.review
    };

    this.http.post<any>('http://localhost:8080/api/customer/rate', ratingData).subscribe({
      next: (response) => {
        this.submittingRating = false;
        this.success = 'Rating submitted successfully!';
        setTimeout(() => {
          this.showRating = false;
          this.rating = 0;
          this.review = '';
          this.success = '';
        }, 3000);
      },
      error: (error) => {
        this.submittingRating = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Failed to submit rating';
        } else {
          this.error = 'Failed to submit rating';
        }
      }
    });
  }

  toggleUpdateForm() {
    this.showUpdateForm = !this.showUpdateForm;
    if (this.showUpdateForm && this.profile) {
      this.updateEmail = this.profile.email || '';
      this.updatePhone = this.profile.phone || '';
      this.updateAddress = this.profile.address || '';
      this.updateCity = this.profile.city || '';
      this.updateState = this.profile.state || '';
      this.updateZipCode = this.profile.zipCode || '';
    }
  }

  onSubmitUpdate() {
    this.error = '';
    this.loading = true;

    const updateData = {
      email: this.updateEmail,
      phone: this.updatePhone,
      address: this.updateAddress,
      city: this.updateCity,
      state: this.updateState,
      zipCode: this.updateZipCode
    };

    this.http.put<UserProfile>('http://localhost:8080/api/customer/update-contact', updateData).subscribe({
      next: (response) => {
        this.loading = false;
        this.profile = response;
        this.showUpdateForm = false;
        this.error = '';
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

  cancelUpdate() {
    this.showUpdateForm = false;
    this.error = '';
    if (this.profile) {
      this.updateEmail = this.profile.email || '';
      this.updatePhone = this.profile.phone || '';
      this.updateAddress = this.profile.address || '';
      this.updateCity = this.profile.city || '';
      this.updateState = this.profile.state || '';
      this.updateZipCode = this.profile.zipCode || '';
    }
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}

