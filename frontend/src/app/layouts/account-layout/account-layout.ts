import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-account-layout',
  styleUrl: './account-layout.css',
  templateUrl: './account-layout.html',
})
export class AccountLayout {}
