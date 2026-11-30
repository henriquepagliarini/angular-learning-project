import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Home } from './pages/home/home';
import { authGuard } from './guards/auth-guard';
import { guestGuard } from './guards/guest-guard';
import { Register } from './pages/register/register';
import { MainLayout } from './layouts/main-layout/main-layout';
import { AccountLayout } from './layouts/account-layout/account-layout';
import { Profile } from './pages/account/profile/profile';
import { Addresses } from './pages/account/addresses/addresses';
import { Payments } from './pages/account/payments/payments';

export const routes: Routes = [
  { path: 'register', component: Register, canActivate: [guestGuard] },
  { path: 'login', component: Login, canActivate: [guestGuard] },
  {
    path: '',
    component: MainLayout,
    children: [
      { path: '', component: Home },
      {
        path: 'account',
        component: AccountLayout,
        canActivate: [authGuard],
        children: [
          { path: 'profile', component: Profile },
          { path: 'addresses', component: Addresses },
          { path: 'payments', component: Payments },
          { path: '', redirectTo: 'profile', pathMatch: 'full' },
        ],
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
