
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { AdminService } from '../../services/admin.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  email = '';
  password = '';
  errorMessage = '';
  loading = false;

  constructor(
    private authService: AuthService,
    private adminService: AdminService,
    private router: Router
  ) {}

  login(): void {

    this.errorMessage = '';
    this.loading = true;

    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({

      next: () => {

        this.adminService.getUsers().subscribe({

          next: () => {
            this.loading = false;
            this.router.navigate(['/admin']);
          },

          error: () => {
            this.loading = false;
            this.router.navigate(['/dashboard']);
          }

        });

      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'Invalid email or password';
      }

    });
  }
}
