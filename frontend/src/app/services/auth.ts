import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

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

  currentUser = signal<AuthResponse | null>(this.loadUserFromStorage());

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, data).pipe(
      tap((response) => {
        localStorage.setItem(this.STORAGE_KEY, JSON.stringify(response));
        this.currentUser.set(response);
      }),
    );
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap((response) => {
        localStorage.setItem(this.STORAGE_KEY, JSON.stringify(response));
        this.currentUser.set(response);
      }),
    );
  }

  logout(): void {
    localStorage.removeItem(this.STORAGE_KEY);
    this.currentUser.set(null);
  }

  isLoggedIn(): boolean {
    return this.currentUser() != null;
  }

  private loadUserFromStorage(): AuthResponse | null {
    const stored = localStorage.getItem(this.STORAGE_KEY);

    if (!stored) return null;

    try {
      return JSON.parse(stored) as AuthResponse;
    } catch {
      localStorage.removeItem(this.STORAGE_KEY);
      return null;
    }
  }
}
