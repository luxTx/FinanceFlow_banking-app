import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { BankingApiService, toErrorMessage } from '../../core/banking-api.service';
import { IbanPipe } from '../../core/iban.pipe';
import { Account, Transfer } from '../../core/models';

/** Formular-Validator: Quell- und Zielkonto müssen verschieden sein. */
function differentAccounts(group: AbstractControl): ValidationErrors | null {
  const { sourceIban, targetIban } = group.value as { sourceIban: string; targetIban: string };
  const norm = (v: string) => (v ?? '').replace(/\s+/g, '').toUpperCase();
  return sourceIban && targetIban && norm(sourceIban) === norm(targetIban) ? { sameAccount: true } : null;
}

@Component({
  selector: 'app-transfers-page',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, IbanPipe],
  template: `
    <section class="card">
      <h2>Überweisung</h2>
      <form [formGroup]="form" (ngSubmit)="submit()" class="form-grid">
        <label>
          Von Konto
          <select formControlName="sourceIban">
            <option value="" disabled>Konto wählen</option>
            @for (a of accounts(); track a.iban) {
              <option [value]="a.iban">{{ a.ownerName }} – {{ a.balance | currency: 'EUR' : 'symbol' : '1.2-2' : 'de-DE' }}</option>
            }
          </select>
        </label>
        <label>
          An IBAN
          <input formControlName="targetIban" list="known-ibans" placeholder="DE.." class="mono" />
          <datalist id="known-ibans">
            @for (a of accounts(); track a.iban) { <option [value]="a.iban">{{ a.ownerName }}</option> }
          </datalist>
        </label>
        <label>
          Betrag (EUR)
          <input formControlName="amount" type="number" min="0.01" step="0.01" />
        </label>
        <label>
          Verwendungszweck
          <input formControlName="reference" maxlength="140" />
        </label>
        <div class="form-actions">
          @if (form.hasError('sameAccount')) { <span class="hint error">Quell- und Zielkonto sind identisch.</span> }
          <button type="submit" [disabled]="form.invalid || saving()">
            {{ saving() ? 'Buche…' : 'Überweisen' }}
          </button>
        </div>
      </form>
      @if (error()) { <p class="alert error">{{ error() }}</p> }
      @if (success()) { <p class="alert success">{{ success() }}</p> }
    </section>

    <section class="card">
      <h2>Buchungen</h2>
      @if (transfers().length === 0) {
        <p class="muted">Noch keine Überweisungen.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>Datum</th><th>Von</th><th>An</th><th>Zweck</th><th class="num">Betrag</th></tr>
            </thead>
            <tbody>
              @for (t of transfers(); track t.id) {
                <tr>
                  <td>{{ t.bookedAt | date: 'dd.MM.yyyy HH:mm' }}</td>
                  <td class="mono">{{ t.sourceIban | iban }}</td>
                  <td class="mono">{{ t.targetIban | iban }}</td>
                  <td>{{ t.reference || '–' }}</td>
                  <td class="num">{{ t.amount | currency: 'EUR' : 'symbol' : '1.2-2' : 'de-DE' }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `,
})
export class TransfersPageComponent implements OnInit {
  private readonly api = inject(BankingApiService);
  private readonly fb = inject(FormBuilder);

  readonly accounts = signal<Account[]>([]);
  readonly transfers = signal<Transfer[]>([]);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group(
    {
      sourceIban: ['', Validators.required],
      targetIban: ['', [Validators.required, Validators.pattern(/^\s*[A-Za-z]{2}\d{2}[A-Za-z0-9 ]{11,40}\s*$/)]],
      amount: [0, [Validators.required, Validators.min(0.01)]],
      reference: ['', Validators.maxLength(140)],
    },
    { validators: differentAccounts },
  );

  ngOnInit(): void {
    this.load();
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);
    const value = this.form.getRawValue();
    this.api
      .createTransfer({ ...value, reference: value.reference.trim() || undefined })
      .subscribe({
        next: (t) => {
          this.success.set(`Überweisung #${t.id} über ${t.amount.toFixed(2).replace('.', ',')} € gebucht.`);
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
    forkJoin({ accounts: this.api.getAccounts(), transfers: this.api.getTransfers() }).subscribe({
      next: ({ accounts, transfers }) => {
        this.accounts.set(accounts);
        this.transfers.set(transfers);
      },
      error: (err) => this.error.set(toErrorMessage(err)),
    });
  }
}
