import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Account,
  CreateAccountRequest,
  ProblemDetail,
  Transfer,
  TransferRequest,
} from './models';

@Injectable({ providedIn: 'root' })
export class BankingApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  getAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.baseUrl}/accounts`);
  }

  createAccount(request: CreateAccountRequest): Observable<Account> {
    return this.http.post<Account>(`${this.baseUrl}/accounts`, request);
  }

  getTransfers(iban?: string): Observable<Transfer[]> {
    const params = iban ? new HttpParams().set('iban', iban) : undefined;
    return this.http.get<Transfer[]>(`${this.baseUrl}/transfers`, { params });
  }

  createTransfer(request: TransferRequest): Observable<Transfer> {
    return this.http.post<Transfer>(`${this.baseUrl}/transfers`, request);
  }
}

/** Wandelt einen HTTP-Fehler in eine lesbare Meldung um. */
export function toErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Server nicht erreichbar. Läuft das Backend auf Port 8080?';
    }
    const problem = error.error as ProblemDetail | null;
    if (problem?.errors) {
      return Object.values(problem.errors).join(' · ');
    }
    return problem?.detail ?? problem?.title ?? `Fehler ${error.status}`;
  }
  return 'Unbekannter Fehler';
}
