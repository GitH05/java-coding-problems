
import {
  Component,
  OnInit,
  inject,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { AdminService } from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';
import { AdminUser, AuditLog } from '../../models/admin.model';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {

  private adminService = inject(AdminService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  users: AdminUser[] = [];
  auditLogs: AuditLog[] = [];

  loading = true;
  errorMessage = '';

  // Rows per page settings
  userPageSize = 10;
  auditPageSize = 10;

  pageSizeOptions = [10, 20, 30, 50, 100];

  userPage = 1;
  auditPage = 1;

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getUsers().subscribe({
      next: (users) => {
        this.users = users;

        this.adminService.getAuditLogs().subscribe({
          next: (logs) => {
            this.auditLogs = logs;
            this.loading = false;
            this.cdr.detectChanges();
          },
          error: () => {
            this.errorMessage = 'Unable to load audit logs.';
            this.loading = false;
            this.cdr.detectChanges();
          }
        });
      },
      error: () => {
        this.errorMessage = 'Unable to load users. Please log in as admin.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // User pagination
  get totalUserPages(): number {
    return Math.ceil(this.users.length / this.userPageSize);
  }

  get paginatedUsers(): AdminUser[] {
    const start = (this.userPage - 1) * this.userPageSize;
    return this.users.slice(start, start + this.userPageSize);
  }

  changeUserPageSize(size: string): void {
    this.userPageSize = Number(size);
    this.userPage = 1;
  }

  previousUserPage(): void {
    if (this.userPage > 1) this.userPage--;
  }

  nextUserPage(): void {
    if (this.userPage < this.totalUserPages) this.userPage++;
  }

  // Audit log pagination
  get totalAuditPages(): number {
    return Math.ceil(this.auditLogs.length / this.auditPageSize);
  }

  get paginatedAuditLogs(): AuditLog[] {
    const start = (this.auditPage - 1) * this.auditPageSize;
    return this.auditLogs.slice(start, start + this.auditPageSize);
  }

  changeAuditPageSize(size: string): void {
    this.auditPageSize = Number(size);
    this.auditPage = 1;
  }

  previousAuditPage(): void {
    if (this.auditPage > 1) this.auditPage--;
  }

  nextAuditPage(): void {
    if (this.auditPage < this.totalAuditPages) this.auditPage++;
  }

  get totalUsers(): number {
    return this.users.length;
  }

  get totalAdmins(): number {
    return this.users.filter(user => user.role === 'ADMIN').length;
  }

  get totalLogins(): number {
    return this.auditLogs.filter(log => log.action === 'LOGIN').length;
  }

  get failedLogins(): number {
    return this.auditLogs.filter(log => log.action === 'LOGIN_FAILED').length;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
