import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="topbar">
      <span class="brand">◆ Banking</span>
      <nav>
        <a routerLink="/konten" routerLinkActive="active">Konten</a>
        <a routerLink="/ueberweisungen" routerLinkActive="active">Überweisungen</a>
        <a href="/swagger-ui.html" target="_blank" rel="noopener">API-Doku</a>
      </nav>
    </header>
    <main class="container">
      <router-outlet />
    </main>
  `,
})
export class AppComponent {}
