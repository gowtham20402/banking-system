import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

interface JointHolder {
  username: string;
  password: string;
  email: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  zipCode: string;
  dateOfBirth: string;
}

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  // Primary user fields
  username: string = '';
  password: string = '';
  email: string = '';
  phone: string = '';
  address: string = '';
  city: string = '';
  state: string = '';
  zipCode: string = '';
  dateOfBirth: string = '';
  
  // Account type
  accountType: string = 'SELF';
  numberOfJointHolders: number = 1;
  
  // Joint holders
  jointHolders: JointHolder[] = [];
  
  error: string = '';
  success: string = '';
  loading: boolean = false;

  constructor(private authService: AuthService, private router: Router) { }

  ngOnInit() {
    this.resetForm();
  }

  resetForm() {
    this.username = '';
    this.password = '';
    this.email = '';
    this.phone = '';
    this.address = '';
    this.city = '';
    this.state = '';
    this.zipCode = '';
    this.dateOfBirth = '';
    this.accountType = 'SELF';
    this.numberOfJointHolders = 1;
    this.jointHolders = [];
    this.error = '';
    this.success = '';
    this.loading = false;
  }

  onAccountTypeChange() {
    if (this.accountType === 'SELF') {
      this.jointHolders = [];
      this.numberOfJointHolders = 1;
    } else {
      this.numberOfJointHolders = 1;
      this.initializeJointHolders();
    }
  }

  onNumberOfJointHoldersChange() {
    if (this.accountType === 'JOINT') {
      if (this.numberOfJointHolders < 1) {
        this.numberOfJointHolders = 1;
      } else if (this.numberOfJointHolders > 2) {
        this.numberOfJointHolders = 2;
      }
      this.initializeJointHolders();
    }
  }

  initializeJointHolders() {
    const currentLength = this.jointHolders.length;
    if (this.numberOfJointHolders > currentLength) {
      // Add new joint holders
      for (let i = currentLength; i < this.numberOfJointHolders; i++) {
        this.jointHolders.push({
          username: '',
          password: '',
          email: '',
          phone: '',
          address: '',
          city: '',
          state: '',
          zipCode: '',
          dateOfBirth: ''
        });
      }
    } else {
      // Remove excess joint holders
      this.jointHolders = this.jointHolders.slice(0, this.numberOfJointHolders);
    }
  }

  navigateToLogin(event?: Event) {
    if (event) {
      event.preventDefault();
    }
    if (this.authService.isAuthenticated()) {
      this.authService.logout();
    }
    this.router.navigate(['/login']);
  }

  validateForm(): boolean {
    if (!this.username || !this.password || !this.email || !this.phone || 
        !this.address || !this.city || !this.state || !this.zipCode || !this.dateOfBirth) {
      this.error = 'Please fill in all required fields';
      return false;
    }

    if (this.accountType === 'JOINT') {
      for (let i = 0; i < this.jointHolders.length; i++) {
        const jh = this.jointHolders[i];
        if (!jh.username || !jh.password || !jh.email || !jh.phone || 
            !jh.address || !jh.city || !jh.state || !jh.zipCode || !jh.dateOfBirth) {
          this.error = `Please fill in all fields for joint holder ${i + 1}`;
          return false;
        }
      }
    }

    return true;
  }

  onSubmit() {
    this.error = '';
    this.success = '';
    
    if (!this.validateForm()) {
      return;
    }

    this.loading = true;
    
    const registrationData: any = {
      username: this.username,
      password: this.password,
      email: this.email,
      phone: this.phone,
      address: this.address,
      city: this.city,
      state: this.state,
      zipCode: this.zipCode,
      dateOfBirth: this.dateOfBirth,
      accountType: this.accountType
    };

    if (this.accountType === 'JOINT' && this.jointHolders.length > 0) {
      registrationData.jointHolders = this.jointHolders;
    }

    this.authService.register(registrationData).subscribe({
      next: (response) => {
        this.loading = false;
        this.success = 'Registration successful! Please login to continue.';
        setTimeout(() => {
          this.resetForm();
        }, 2000);
      },
      error: (error) => {
        this.loading = false;
        if (error.error) {
          this.error = typeof error.error === 'string' ? error.error : error.error.message || 'Registration failed. Please try again.';
        } else {
          this.error = 'Registration failed. Please try again.';
        }
      }
    });
  }
}

