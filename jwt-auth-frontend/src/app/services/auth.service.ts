
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import {
  RegisterRequest,
  LoginRequest,
  AuthResponse
} from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  // Register a new user
  register(data: RegisterRequest): Observable<string> {
    return this.http.post(
      `${this.apiUrl}/register`,
      data,
      { responseType: 'text' }
    );
  }

  // Login user
  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/login`,
      data
    ).pipe(
      tap(response => {
        localStorage.setItem('token', response.accessToken);
      })
    );
  }

  // Logout user
  logout(): void {
    localStorage.removeItem('token');
  }

  // Check whether a token exists
  isLoggedIn(): boolean {
    return !!localStorage.getItem('token');
  }

  // Get saved JWT token
  getToken(): string | null {
    return localStorage.getItem('token');
  }
}
