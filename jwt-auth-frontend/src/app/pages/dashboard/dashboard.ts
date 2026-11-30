
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

import { AuthService } from '../../services/auth.service';

interface UserProfile {
  message: string;
  email: string;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  profile: UserProfile | null = null;
  errorMessage = '';
  loading = true;

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {

    this.http.get<UserProfile>(
      'http://localhost:8080/api/user/profile'
    ).subscribe({

      next: (response) => {
        this.profile = response;
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'Unable to load profile. Please login again.';
      }

    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
