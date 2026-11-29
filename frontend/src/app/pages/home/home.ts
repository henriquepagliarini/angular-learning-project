import { Component, computed, inject } from '@angular/core';
import { Auth } from '../../services/auth';
import { Router } from '@angular/router';

@Component({
  imports: [],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private auth = inject(Auth);
  private router = inject(Router);

  user = computed(() => this.auth.currentUser()?.user);

  onLogout() {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
    });
  }
}
