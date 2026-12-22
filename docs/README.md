# Animal Rescue Management System

**Course:** CSE336 — Software Design Patterns

**Phase:** 2

**Language:** Java 17

**UI:** Java Swing

**Build tool:** Apache Maven

## Project overview

The Animal Rescue Management System is a Java desktop application for managing animal rescue operations. It supports animal and adopter records, adoption workflows, donations and payments, volunteers, rescue events, communication, document generation, and user administration.

The application follows an MVC-oriented architecture and organizes code by feature under `com.rescue.modules`. Shared infrastructure and reusable design-pattern contracts are located under `com.rescue.core`.

## Technology stack

- Java 17
- Java Swing
- Apache Maven
- JUnit Jupiter 5

## Architecture and source layout

```text
src/
├── main/java/com/rescue/
│   ├── Main.java
│   ├── core/
│   │   ├── command/
│   │   ├── iterator/
│   │   ├── proxy/
│   │   ├── repository/
│   │   └── singleton/
│   └── modules/
│       ├── adopter/
│       ├── adoption/
│       ├── animal/
│       ├── communication/
│       ├── controlpanel/
│       ├── document/
│       ├── donation/
│       ├── event/
│       ├── payment/
│       ├── shared/
│       ├── user/
│       └── volunteer/
└── test/java/com/rescue/
    ├── core/
    └── modules/
```

Each feature module contains the relevant models, repositories, controllers, views, and supporting services/pattern classes.

## Design patterns

MVC is the architectural pattern; the GoF patterns implemented in the project are:

| Pattern | Main implementation |
|---|---|
| Singleton | `DataStore`, `AppConfig`, `UserSession`, `CommunicationFacade` |
| Factory Method | `DonationCreator`, `OnlineDonationCreator`, `ChequeDonationCreator`, `InKindDonationCreator` |
| Decorator | `DonationDecorator`, `RecurringDonation`, `InMemoryOfDonation` |
| Strategy | Communication channel strategies; volunteer matching strategies |
| Observer | `Subject<E>`, `Observer<E>`, communication observers |
| Command | `AdoptAnimalCommand`, `RefundCommand` |
| Adapter | `PaymentGateway`, `CardGatewayAdapter`, `BankTransferAdapter`, `WalletAdapter` |
| Facade | `CommunicationFacade`, `DonationCheckoutFacade`, `AdoptionFacade` |
| Template Method | `DocumentGenerator`, `DonationReceiptGenerator`, `TaxDocumentGenerator`, `VolunteerCertificateGenerator` |
| Iterator | `RescueIterator<T>`, `FilteredIterator`, `PagedIterator`, `VolunteerCollection`, `RegistrationCollection` |
| State | `AnimalState`, `AvailableState`, `UnderTreatmentState`, `AdoptedState` |
| Proxy | `SecuredRepository`, `AuditLoggingRepository`, `AccessPolicy` |

## Main features

- Animal lifecycle and adoption eligibility.
- Adopter management and adoption records.
- Donation creation for online, cheque, and in-kind donations.
- Optional recurring and in-memory-of donation details.
- Payment adapters and refund processing.
- Volunteer records, skill/availability matching, and certificates.
- Rescue events, volunteer registrations, ticket-related operations, and impact calculations.
- Email, SMS, and social-post notification strategies.
- Observer-driven communication events and message history.
- Donation receipts, tax documents, and volunteer certificates.
- Login, hashed passwords, user sessions, role-based repository protection, lookup tables, and audit logging.

## Build and test

### Requirements
Install JDK 17 or newer and Apache Maven.

### Run tests
From the repository root:

```bash
mvn clean test
```

### Compile
```bash
mvn clean compile
```

### Run the application
Open the project in an IDE and run `com.rescue.Main` (`src/main/java/com/rescue/Main.java`).

## Storage and integration notes

- The current application uses in-memory storage through `DataStore`; data is not preserved after the application exits.
- Payment adapter classes provide a common application interface for card, bank-transfer, and wallet APIs. Production use requires configured provider integrations and credentials.
- Communication strategies support multiple channels; real external delivery depends on the configured gateway implementation.

## Documentation

- [Software Requirements Specification — Phase 2](docs/SRS%20phase%202.pdf)
- [General Project Documentation](docs/Project%20Documentation.pdf)
- [Updated Class Diagram — PNG](docs/Class%20diagram%20phase2.png)
- [Updated Class Diagram — SVG](docs/Class%20diagram%20phase2.svg)

## Team contributions

See the Phase 2 submission/report for the agreed member-by-member ownership and contribution details. This README intentionally does not infer individual implementation ownership from the current file tree.

---
Developed for CSE336 — Software Design Patterns.
