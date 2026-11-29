import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private auth = inject(Auth);
  private router = inject(Router);

  email = '';
  password = '';
  errorMessage = signal('');

  onSubmit() {
    this.errorMessage.set('');

    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: (response) => {
        console.log('Login realizado com sucesso: ', response);
        this.router.navigate(['/home']);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Não foi possível fazer login.');
      },
    });
  }
}
