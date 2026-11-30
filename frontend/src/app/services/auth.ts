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

export interface User {
  id: number;
  email: string;
  nickname: string;
  name: string | null;
  phone: string | null;
}

export interface AuthResponse {
  user: User;
}

@Service()
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/auth';

  currentUser = signal<User | null>(null);

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/register`, data)
      .pipe(tap((response) => this.currentUser.set(response.user)));
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/login`, credentials)
      .pipe(tap((response) => this.currentUser.set(response.user)));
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
      tap((response) => this.currentUser.set(response.user)),
      catchError(() => {
        this.currentUser.set(null);
        return of(null);
      }),
    );
  }
}
