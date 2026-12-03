import {
  Component,
  inject
} from '@angular/core';

import { RouterOutlet } from '@angular/router';

import { Header } from './layout/header/header';
import { Sidebar } from './layout/sidebar/sidebar';
import { Footer } from './layout/footer/footer';

import {
  AuthService
} from './core/auth/auth-service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    Header,
    Sidebar,
    RouterOutlet,
    Footer
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  readonly auth = inject(AuthService);

}