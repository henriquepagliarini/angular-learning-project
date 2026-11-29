import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, of, Observable, tap } from 'rxjs';

export interface RegisterRequest {
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  user: {
    id?: number;
    name: string;
    email: string;
  };
}

@Service()
export class Auth {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/auth';
  private readonly STORAGE_KEY = 'auth_user';

  currentUser = signal<AuthResponse | null>(null);

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/register`, data)
      .pipe(tap((response) => this.currentUser.set(response)));
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/login`, credentials)
      .pipe(tap((response) => this.currentUser.set(response)));
  }

  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.apiUrl}/logout`, {})
      .pipe(tap(() => this.currentUser.set(null)));
  }

  isLoggedIn(): boolean {
    return this.currentUser() != null;
  }

  checkAuth(): Observable<AuthResponse | null> {
    return this.http.get<AuthResponse>(`${this.apiUrl}/me`).pipe(
      tap((response) => this.currentUser.set(response)),
      catchError(() => {
        this.currentUser.set(null);
        return of(null);
      }),
    );
  }
}
