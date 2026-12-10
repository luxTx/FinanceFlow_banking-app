/** Typen spiegeln die DTOs der Spring-Boot-API wider. Beträge kommen als JSON-Zahl. */
export interface Account {
  iban: string;
  ownerName: string;
  balance: number;
  currency: string;
  createdAt: string;
}

export interface CreateAccountRequest {
  ownerName: string;
  initialDeposit: number;
}

export interface Transfer {
  id: number;
  sourceIban: string;
  targetIban: string;
  amount: number;
  reference: string | null;
  bookedAt: string;
}

export interface TransferRequest {
  sourceIban: string;
  targetIban: string;
  amount: number;
  reference?: string;
}

/** RFC 7807 Problem Details, wie vom GlobalExceptionHandler geliefert. */
export interface ProblemDetail {
  title?: string;
  detail?: string;
  status?: number;
  errors?: Record<string, string>;
}
