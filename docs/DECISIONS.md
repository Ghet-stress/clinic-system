# Decisions Log — Clinic Management System

Every entry: context → decision → rationale. Update as new decisions are made during implementation.

---

## D1 — No heavy ORM
**Context:** Spec (section 3) says "no heavy ORM"; domain has complex relationships with soft-delete and encryption requirements.
**Decision:** Plain JDBC + PreparedStatement in repository layer; Flyway for schema migrations.
**Reason:** Keeps the dependency graph small, avoids leaking patient data into Hibernate debug logs, and gives full control over SQL sanitisation (hard rule 2).

## D2 — Field-level AES-256-GCM on top of SQLCipher at-rest encryption
**Context:** Spec section 5: database encrypted with SQLCipher; also wants per-field encryption for diagnosis, notes, allergies.
**Decision:** Defense-in-depth: SQLCipher encrypts the entire DB file; individual sensitive columns are additionally encrypted with AES-256-GCM (random IV per value). The column stores base64-encoded JSON `{iv, ciphertext}`.
**Reason:** If someone extracts the raw DB file without the master key, field-level encryption still protects the most sensitive data. Random IV prevents pattern analysis.

## D3 — sqlite-jdbc-crypt (Willena) as the SQLCipher driver
**Context:** Spec section 2 mentions "sqlite-jdbc-crypt" (Willena) with a H2 fallback option.
**Decision:** Use Willena's `sqlite-jdbc` artifact (coordinates `io.github.willena:sqlite-jdbc`). This wraps SQLCipher functionality in a drop-in replacement for standard sqlite-jdbc. The pom.xml includes it as the primary driver.
**Reason:** Simpler than building a custom SQLCipher integration. If this library proves unstable, fallback is H2 with AES file encryption (we document the trade-offs then).

## D4 — Local embedded CA for mobile HTTPS
**Context:** Mobile devices must trust the clinic PC's server; no public PKI available (offline LAN).
**Decision:** Generate a local CA + server certificate at runtime (Bouncy Castle). SAN includes the LAN IP and hostname. The CA `.crt` is exportable from Settings so each Android device can install it manually. Regenerate when the LAN IP changes.
**Reason:** Self-signed without CA = browser trust error on every request. A local CA keeps setup manageable: one-time certificate install per device, then transparent HTTPS.

## D5 — One API.md file owns all REST endpoint contracts
**Context:** Mobile access (Phase 4B) introduces many new endpoints that must match desktop service logic.
**Decision:** Maintain a single `docs/API.md` documenting every REST endpoint: path, method, auth requirements, role matrix, request/response format, error codes. This document is the source of truth between api-engineer and db-engineer agents.
**Reason:** Prevents divergence between what the spec describes and what gets implemented.

## D6 — Package structure kept to 10 small packages
**Context:** Spec section 3 lists: domain, repository, service, security, ui, pdf, backup, config, audit. Phase 4B adds api.
**Decision:** `com.clinic.domain`, `.repository`, `.service`, `.security`, `.ui`, `.pdf`, `.backup`, `.config`, `.audit`, `.api`. No deep sub-package nesting initially — one class per responsibility. Split only when a package grows beyond ~32 classes or 1000 LOC.
**Reason:** The 32k-context models that will implement these modules can read entire packages easily. Deep nesting hurts discoverability.

## D7 — Argon2id for password hashing and key derivation
**Context:** Spec section 5 requires Argon2id with tunable parameters and unique salt per user.
**Decision:** Use `de.mkammerer:argon2-jvm` (v2.11). Parameters: t=3, m=65536, p=1 (tunable via SettingsRepository later). Separate invocations for password hashing vs DB key derivation (different domains/salts).
**Reason:** Argon2id is the recommended password-hashing KDF. The library is well-maintained and Java-native (no native libs required by this fork).

## D8 — Clinical records are never physically deleted
**Context:** Legal retention requirements (NOM-004, NOM-024) in Mexico mandate record preservation for at least 5 years.
**Decision:** Soft-delete via boolean `active` flags. Consultations and clinical history use a new-version model: amendments create rows with updated timestamps; old versions remain accessible but inactive. Audit log is append-only.
**Reason:** Legal compliance + audit trail integrity. Deletion workflows go through `PrivacyService` (ARCO anonymization) which preserves legal retention while removing PII.

## D9 — API shares the same service layer as desktop UI
**Context:** Spec says "No heavy ORM"; Phase 4B adds a REST API for mobile devices.
**Decision:** The Javalin `api` package defines routes/middleware that delegate to the exact same `service` classes used by JavaFX controllers. DTOs are converted at the boundary.
**Reason:** Guarantees identical business rules regardless of client; no code duplication between desktop and mobile.

## D10 — PWA built as vanilla HTML/CSS/JS (no framework)
**Context:** Mobile screen list includes login, patient search/detail, agenda, consultation, prescriptions. Offline-capable.
**Decision:** Plain ES modules, hash router, vanilla JS fetch + CSRF handling. CSS custom properties for theme switching. Service worker caches static assets only (never API/PDF). manifest.json for installability.
**Reason:** No CDN dependencies (offline-first principle), small attack surface, easy to maintain alongside a Java project. Frameworks would add build complexity and dependency risks.

## D11 — Task list review
**Context:** Completed T0.1-T0.4: spec saved, Maven skeleton created, architecture diagram written, ER diagram added. Phase 1-4B tasks in TASKS.md appear aligned with the spec and architecture docs.
**Decision:** No changes to TASKS.md are needed at this time. The ordering is correct (foundation → security → DB/repositories → services → UI → mobile API → PDF → quality → docs → packaging).
**Reason:** Tasks are already granular enough for individual agents, dependencies are logical, and all spec requirements are covered. Re-review after Phase 1 to adjust if implementation reveals new constraints.
