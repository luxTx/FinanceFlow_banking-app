import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BankingApiService, toErrorMessage } from '../../core/banking-api.service';
import { IbanPipe } from '../../core/iban.pipe';
import { Account } from '../../core/models';

@Component({
  selector: 'app-accounts-page',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, IbanPipe],
  template: `
    <section class="card">
      <h2>Neues Konto</h2>
      <form [formGroup]="form" (ngSubmit)="submit()" class="form-row">
        <label>
          Kontoinhaber
          <input formControlName="ownerName" placeholder="Erika Mustermann" />
        </label>
        <label>
          Anfangsguthaben (EUR)
          <input formControlName="initialDeposit" type="number" min="0" step="0.01" />
        </label>
        <button type="submit" [disabled]="form.invalid || saving()">
          {{ saving() ? 'Speichere…' : 'Konto anlegen' }}
        </button>
      </form>
      @if (error()) { <p class="alert error">{{ error() }}</p> }
      @if (created()) { <p class="alert success">Konto {{ created() | iban }} angelegt.</p> }
    </section>

    <section class="card">
      <h2>Konten</h2>
      @if (loading()) {
        <p class="muted">Lade Konten…</p>
      } @else if (accounts().length === 0) {
        <p class="muted">Noch keine Konten vorhanden.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>Inhaber</th><th>IBAN</th><th class="num">Saldo</th><th>Eröffnet</th></tr>
            </thead>
            <tbody>
              @for (a of accounts(); track a.iban) {
                <tr>
                  <td>{{ a.ownerName }}</td>
                  <td class="mono">{{ a.iban | iban }}</td>
                  <td class="num">{{ a.balance | currency: a.currency : 'symbol' : '1.2-2' : 'de-DE' }}</td>
                  <td>{{ a.createdAt | date: 'dd.MM.yyyy HH:mm' }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `,
})
export class AccountsPageComponent implements OnInit {
  private readonly api = inject(BankingApiService);
  private readonly fb = inject(FormBuilder);

  readonly accounts = signal<Account[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly created = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    ownerName: ['', [Validators.required, Validators.maxLength(100)]],
    initialDeposit: [0, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.load();
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    this.error.set(null);
    this.created.set(null);
    this.api.createAccount(this.form.getRawValue()).subscribe({
      next: (account) => {
        this.created.set(account.iban);
        this.form.reset();
        this.saving.set(false);
        this.load();
      },
      error: (err) => {
        this.error.set(toErrorMessage(err));
        this.saving.set(false);
      },
    });
  }

  private load(): void {
    this.api.getAccounts().subscribe({
      next: (accounts) => {
        this.accounts.set(accounts);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toErrorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
