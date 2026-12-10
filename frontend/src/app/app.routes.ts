import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'konten' },
  {
    path: 'konten',
    title: 'Konten · Banking',
    loadComponent: () =>
      import('./features/accounts/accounts-page.component').then((m) => m.AccountsPageComponent),
  },
  {
    path: 'ueberweisungen',
    title: 'Überweisungen · Banking',
    loadComponent: () =>
      import('./features/transfers/transfers-page.component').then((m) => m.TransfersPageComponent),
  },
  { path: '**', redirectTo: 'konten' },
];
