# Banking-API: Konten & Überweisungen

Full-Stack-Portfolio-Projekt: eine REST-API mit **Java 21 / Spring Boot 3** zum Anlegen von Konten
und zum Validieren und Buchen von Überweisungen, dazu eine **Angular-18**-Oberfläche, automatisierte
Tests und eine **CI/CD-Pipeline mit GitHub Actions**. Die Schnittstellen sind per **OpenAPI/Swagger** dokumentiert.

## Funktionen

- Konten anlegen, mit automatisch erzeugter, gültiger deutscher IBAN (Prüfsumme nach ISO 13616, Mod-97)
- Überweisungen validieren und buchen:
  - IBAN-Format und Prüfziffer
  - Betrag > 0 mit höchstens 2 Nachkommastellen
  - Quell- und Zielkonto verschieden
  - ausreichende Deckung (kein Dispo)
- Atomare Buchung: Belastung, Gutschrift und Buchungssatz in **einer** Transaktion
- Schutz vor Race Conditions durch pessimistische Zeilensperren in **fester Reihenfolge** (keine Deadlocks)
- Einheitliche Fehlerantworten nach **RFC 7807** (Problem Details)
- Web-Oberfläche: Kontenübersicht, Kontoeröffnung, Überweisungsformular, Buchungsliste

## Tech-Stack

| Bereich  | Technologie |
|----------|-------------|
| Backend  | Java 21, Spring Boot 3.3 (Web, Data JPA, Validation), H2 (In-Memory) |
| API-Doku | springdoc-openapi (Swagger UI) |
| Tests    | JUnit 5, AssertJ, Mockito, Spring MockMvc |
| Frontend | Angular 18 (Standalone Components, Signals, Reactive Forms, Lazy Loading) |
| CI/CD    | GitHub Actions (Build + Tests für Backend und Frontend) |

## Schnellstart

Voraussetzungen: JDK 21, Maven 3.9+, Node.js 20+.

```bash
# Backend (Port 8080) – legt beim Start zwei Demo-Konten an
cd backend
mvn spring-boot:run

# Frontend (Port 4200), in einem zweiten Terminal
cd frontend
npm install
npm start
```

- Oberfläche: http://localhost:4200
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI-JSON: http://localhost:8080/v3/api-docs

Tests ausführen:

```bash
cd backend && mvn verify
```

## API-Überblick

| Methode | Pfad | Beschreibung | Statuscodes |
|---------|------|--------------|-------------|
| POST | `/api/accounts` | Konto anlegen | 201, 400 |
| GET  | `/api/accounts` | Alle Konten | 200 |
| GET  | `/api/accounts/{iban}` | Konto abrufen | 200, 404 |
| POST | `/api/transfers` | Überweisung buchen | 201, 400, 404, 422 |
| GET  | `/api/transfers?iban=` | Buchungen (optional gefiltert) | 200 |

Beispiel:

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceIban":"DE..","targetIban":"DE..","amount":25.00,"reference":"Miete"}'
```

Fehlerbeispiel (422):

```json
{ "type": "about:blank", "title": "Unzureichende Deckung", "status": 422,
  "detail": "Unzureichende Deckung auf Konto DE..", "instance": "/api/transfers" }
```

## Architektur

```
banking-app/
├── backend/src/main/java/de/portfolio/banking/
│   ├── account/    Entity, Repository, Service, Controller, DTOs (Package-by-Feature)
│   ├── transfer/   Überweisungslogik und Buchungssätze
│   ├── common/     IBAN-Validierung, fachliche Exceptions, GlobalExceptionHandler
│   └── config/     CORS, OpenAPI-Metadaten
├── frontend/src/app/
│   ├── core/       API-Service, Typen, IBAN-Pipe
│   └── features/   accounts/ und transfers/ (lazy geladene Seiten)
└── .github/workflows/ci.yml
```

**Schichten im Backend:** Controller (HTTP, Validierung der Eingaben per Bean Validation) → Service
(Geschäftsregeln, Transaktionsgrenzen) → Repository (Spring Data JPA). Entities werden nie direkt
nach außen gegeben; die API arbeitet mit Java-Records als DTOs.

**Designentscheidungen:**

- **`BigDecimal` statt `double`** für Geldbeträge, damit keine Rundungsfehler entstehen.
- **Doppelte Validierung:** Bean Validation am Controller für schnelles Feedback, zusätzlich Prüfungen
  im Service, damit die Regeln auch ohne HTTP-Schicht gelten (und unit-testbar sind).
- **Fachlogik im Entity** (`Account.withdraw/deposit`): Der Saldo kann nicht unter 0 fallen,
  egal wer die Methode aufruft.
- **Sperr-Reihenfolge nach IBAN:** Laufen A→B und B→A gleichzeitig, sperren beide zuerst dasselbe Konto.
  So entsteht kein Deadlock.
- **`@Version`** am Konto als zusätzliche Absicherung gegen verlorene Updates.

## Teststrategie

- `IbanTest`: Prüfziffernberechnung mit bekannten Referenz-IBANs
- `AccountTest`: Domänenregeln (Deckung, positive Beträge)
- `TransferServiceTest`: Geschäftslogik isoliert mit Mockito (Validierung, Sperr-Reihenfolge, Rollback-Fälle)
- `BankingApiIntegrationTest`: kompletter Durchlauf über HTTP → Service → JPA → H2, inkl. Fehlercodes und OpenAPI

## Mögliche Erweiterungen

- Idempotency-Key für Überweisungen (Schutz vor Doppelbuchungen bei Retries)
- Frontend-Tests (Jest/Karma) und E2E-Tests (Playwright)
