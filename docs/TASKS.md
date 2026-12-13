# Task List (one task per session; tick when done)

Legend: **[agent]** = who does it. 🔒 = security-critical: after the task, run `reviewer`, and ideally also have Claude review it when you have tokens.
After each phase: run `mvn -q test`, then `git commit`.

Mobile/tablet access (Android) is Phase 4B. Read docs/MOBILE_ACCESS_DESIGN.md for those tasks.

## Phase 0: Foundation
- [ ] T0.1 **[you]** Save the full spec as docs/SPEC.md. Run `git init`. Open OpenCode in this folder.
- [ ] T0.2 **[architect]** Create the Maven skeleton: pom.xml (Java 21, all dependencies pinned), package folders, empty App main class. Done when `mvn -q compile` passes.
- [ ] T0.3 **[architect]** Write docs/ARCHITECTURE.md with the Mermaid layer diagram.
- [ ] T0.4 **[architect]** Write the ER diagram (Mermaid) from spec section 4 into docs/ARCHITECTURE.md.
- [ ] T0.5 **[architect]** Define Java interfaces for security, audit, repositories, and services (signatures only) in the right packages.
- [ ] T0.6 **[architect]** Refine this task list if the plan changed; write docs/DECISIONS.md.
- [ ] T0.7 **[architect]** Add the `api` package and `resources/web` folder to the skeleton; add the api layer to the Mermaid diagram in docs/ARCHITECTURE.md; add Javalin + Jackson (pinned) to pom.xml. Done when `mvn -q compile` passes.

## Phase 1: Security core 🔒
- [ ] T1.1 **[security-engineer]** `KeyDerivation`: Argon2id from char[] + salt, tunable params, zeroing. Tests included.
- [ ] T1.2 **[security-engineer]** `FieldCipher`: AES-256-GCM encrypt/decrypt strings and bytes, random IV, tamper detection. Tests included.
- [ ] T1.3 **[security-engineer]** `RecoveryKey`: generate, encode (Base32 or 24 words), validate, derive DB key from it. Tests included.
- [ ] T1.4 **[security-engineer]** `EncryptedDatabase`: open SQLCipher DB with derived key, HikariCP + PRAGMAs, wrong-key failure. Tests included.
- [ ] T1.5 **[security-engineer]** First-run setup service: create master password + salt metadata + recovery key. Tests included.
- [ ] T1.6 **[security-engineer]** `PasswordPolicy` and `LoginAttemptTracker` (5 failures lockout, locked_until). Tests included.
- [ ] T1.7 **[security-engineer]** `SessionManager`: current user, roles, inactivity auto-lock timer, clear keys on lock. Tests included.
- [ ] T1.8 **[security-engineer]** `AccessControl`: role-permission matrix (ADMIN, DOCTOR, ASSISTANT). Tests included.
- [ ] T1.9 **[security-engineer]** `AuditLogger` with SHA-256 hash chain + `verifyChain()`. Tests included.
- [ ] T1.10 **[security-engineer]** `BackupService`: encrypted .clinicbak create, verify, restore, keep last N. Tests included.
- [ ] T1.11 **[test-engineer]** Security integration tests: raw-bytes check and sqlite3-client check that the DB cannot be opened without the key; tampered backup and audit chain rejected.
- [ ] T1.12 **[reviewer]** Review the whole `security`, `backup`, `audit` packages. Fix every CRITICAL/HIGH with **[security-engineer]**, then re-review.

## Phase 2: Database and repositories
- [ ] T2.1 **[db-engineer]** Flyway V1: users, doctors, settings.
- [ ] T2.2 **[db-engineer]** Flyway V2: patients (+ normalized search columns, indexes).
- [ ] T2.3 **[db-engineer]** Flyway V3: appointments, consultations, clinical_history_background (+ version history table).
- [ ] T2.4 **[db-engineer]** Flyway V4: medications_catalog, prescriptions, prescription_items, attachments, audit_log (append-only).
- [ ] T2.5 **[db-engineer]** Domain classes for all tables (records/POJOs).
- [ ] T2.6 **[db-engineer]** `UserRepository` and `DoctorRepository` + tests on a real encrypted DB.
- [ ] T2.7 **[db-engineer]** `PatientRepository` incl. accent-insensitive search + tests.
- [ ] T2.8 **[db-engineer]** `AppointmentRepository` (range queries, conflict query) + tests.
- [ ] T2.9 **[db-engineer]** `ConsultationRepository` and `BackgroundRepository` (with versioning) + tests.
- [ ] T2.10 **[db-engineer]** `PrescriptionRepository`, `MedicationCatalogRepository` (CSV import) + tests.
- [ ] T2.11 **[db-engineer]** `AttachmentRepository` (encrypted blob + sha256) + tests.
- [ ] T2.12 **[db-engineer]** Seed script with fake demo data; bundled ICD-10 CSV loader.
- [ ] T2.13 **[reviewer]** Review all repositories (SQL injection, resource leaks, soft delete).

## Phase 3: Services
- [ ] T3.1 **[service-engineer]** `AuthService`: login, lockout, password change, audit.
- [ ] T3.2 **[service-engineer]** `UserService` (ADMIN only) and `DoctorService` (profile, signature image encrypted).
- [ ] T3.3 **[service-engineer]** `PatientService`: CRUD, duplicate detection, consent capture, search, timeline.
- [ ] T3.4 **[service-engineer]** `AppointmentService`: conflicts, working hours, slot length, status changes.
- [ ] T3.5 **[service-engineer]** `ConsultationService`: SOAP, vitals, field encryption, versioning, ICD-10 lookup. Assistants blocked.
- [ ] T3.6 **[service-engineer]** `PrescriptionService`: folio generation, allergy + duplicate warnings, cancel (never delete), verification hash. Assistants blocked.
- [ ] T3.7 **[service-engineer]** `AttachmentService` and `PrivacyService` (ARCO requests, patient export, anonymization workflow).
- [ ] T3.8 **[service-engineer]** `ReportService` (patients per period, appointments by status, top diagnoses, prescriptions) + CSV export with warning.
- [ ] T3.9 **[test-engineer]** Raise coverage to >= 80% on prescription and security-related services.
- [ ] T3.10 **[reviewer]** Review services: role checks, audit coverage, no physical deletes.

## Phase 4: UI (one screen per task)
- [ ] T4.1 **[ui-developer]** App shell: main window, navigation, theme switch, i18n bundles (es/en), error dialog helper.
- [ ] T4.2 **[ui-developer]** First-run setup wizard (master password, recovery key shown once with warning).
- [ ] T4.3 **[ui-developer]** Login screen + inactivity lock screen.
- [ ] T4.4 **[ui-developer]** Patients: list, fast search, create/edit form, duplicate warning, timeline.
- [ ] T4.5 **[ui-developer]** Doctors: profile form, license data, signature image upload.
- [ ] T4.6 **[ui-developer]** Appointments: day/week/month calendar, create/edit, conflict messages.
- [ ] T4.7 **[ui-developer]** Consultation: SOAP form, vitals, ICD-10 search, background history tab, version history.
- [ ] T4.8 **[ui-developer]** Attachments panel in consultation (add/view encrypted files).
- [ ] T4.9 **[ui-developer]** Prescription editor: patient + consultation, medication catalog/free text, warnings, preview/print/cancel.
- [ ] T4.10 **[ui-developer]** Reports screen + CSV export warning.
- [ ] T4.11 **[ui-developer]** Settings and Backup screen (manual/scheduled, folder, restore, verify).
- [ ] T4.12 **[ui-developer]** Keyboard shortcuts, accessible font sizes, daily agenda print, local reminders.

## Phase 4B: Network API and mobile/tablet access 🔒 (do after Phase 3; before or after Phase 4)
- [ ] T4B.1 **[architect]** Write docs/API.md: endpoint list (REST/JSON), auth + pairing flow, error format, role matrix per endpoint, following docs/MOBILE_ACCESS_DESIGN.md.
- [ ] T4B.2 **[db-engineer]** Flyway migration: `devices` (id, name, token_hash, created_at, last_seen_at, revoked) and `web_sessions` (id, user_id, device_id, token_hash, csrf_hash, created_at, last_activity, expires_at). `DeviceRepository` and `WebSessionRepository` + tests.
- [ ] T4B.3 **[security-engineer]** 🔒 `TlsManager`: generate local CA + server certificate (SAN = LAN IP/hostname, Bouncy Castle), keystore protected by a key derived from the unlocked DB key, export CA .crt, regenerate when the IP changes. Tests included.
- [ ] T4B.4 **[security-engineer]** 🔒 `DevicePairingService`: one-time pairing code (single use, 5 min expiry, rate limited), device token generation (store only hash), list and revoke devices. Tests included.
- [ ] T4B.5 **[security-engineer]** 🔒 `WebSessionManager`: 256-bit session tokens (hashed in DB), idle + absolute timeouts, CSRF tokens, per-IP and per-username rate limiting, lockout shared with desktop login. Tests included.
- [ ] T4B.6 **[api-engineer]** Embedded HTTPS server bootstrap: TLS only, bind to configured LAN address, start/stop API, returns 503 while the app is locked, security headers, body size limits, JSON error mapper (no stack traces). Test with a random port.
- [ ] T4B.7 **[api-engineer]** Auth routes (pair, login, logout, session info) and the auth middleware (device token + session + CSRF + role), audit entries with device id. Tests included.
- [ ] T4B.8 **[api-engineer]** Patients endpoints (search, get, create, update, timeline). Tests include role checks.
- [ ] T4B.9 **[api-engineer]** Appointments endpoints (day/range list, create, update, status change, conflict errors). Tests included.
- [ ] T4B.10 **[api-engineer]** Consultations endpoints (DOCTOR only; assistants get 403). Tests included.
- [ ] T4B.11 **[api-engineer]** Prescriptions endpoints (create, get, cancel, PDF download; DOCTOR only for write). Tests included.
- [ ] T4B.12 **[api-engineer]** Serve the static web app from resources/web with correct cache headers (static files cacheable, API `no-store`) and CSP.
- [ ] T4B.13 **[ui-developer]** Desktop "Mobile access" screen: enable/disable server, show URL + QR, generate pairing code, devices list + revoke, export CA certificate.
- [ ] T4B.14 **[web-ui-developer]** Web app shell: mobile-first layout, hash router, API client with CSRF, es/en i18n, login + pairing screens, idle auto-logout.
- [ ] T4B.15 **[web-ui-developer]** Patients screens: search, detail, create/edit (assistant and doctor).
- [ ] T4B.16 **[web-ui-developer]** Agenda: day view, create/edit appointment, status change.
- [ ] T4B.17 **[web-ui-developer]** Consultation form (DOCTOR only): SOAP, vitals, ICD-10 search.
- [ ] T4B.18 **[web-ui-developer]** Prescriptions: create, view, open PDF (DOCTOR only).
- [ ] T4B.19 **[web-ui-developer]** PWA: manifest, icons, service worker that caches static assets only (never API data or PDFs), "clinic computer unreachable" screen.
- [ ] T4B.20 **[test-engineer]** API security tests (see test-engineer agent list): 401/403, revoked device, pairing reuse/expiry, CSRF, rate limit, HTTP refused, no CORS, 503 when locked, no PHI/tokens in logs.
- [ ] T4B.21 **[test-engineer]** Write docs/MOBILE_TEST_CHECKLIST.md for manual testing on a real Android phone and tablet (CA install, pairing, each screen, revoke, idle logout, Wi-Fi loss).
- [ ] T4B.22 **[reviewer]** Review `api`, `security.net`, and `resources/web` with the network checklist. Fix CRITICAL/HIGH with the owning agent, then re-review. Get an independent review (Claude or a professional) of TLS, pairing and sessions.

## Phase 5: PDF and prescriptions
- [ ] T5.1 **[pdf-engineer]** Prescription PDF (letter) with header, tables, signature, folio.
- [ ] T5.2 **[pdf-engineer]** QR code with verification hash + half-letter format option.
- [ ] T5.3 **[pdf-engineer]** Patient file export PDF; controlled-substance warning flow.
- [ ] T5.4 **[test-engineer]** PDF tests (re-open, assert text/QR) and < 1 s timing check.

## Phase 6: Quality
- [ ] T6.1 **[test-engineer]** TestFX flows: setup, login, create patient, book appointment, issue prescription.
- [ ] T6.2 **[test-engineer]** Benchmark: 100k patients + 500k consultations; check search < 200 ms, startup targets.
- [ ] T6.3 **[release-engineer]** SpotBugs, Checkstyle, JaCoCo in Maven; fix or report findings.
- [ ] T6.4 **[release-engineer]** OWASP dependency-check; record results in docs/SECURITY.md.
- [ ] T6.5 **[test-engineer]** Test: no patient data in logs (scan log output after a full flow, desktop AND API).

## Phase 7: Documentation
- [ ] T7.1 **[docs-writer]** README.md (install, first run, backup/restore, upgrade).
- [ ] T7.2 **[docs-writer]** docs/SECURITY.md threat model, including network threats (rogue device on Wi-Fi, stolen paired tablet, shared Wi-Fi, expired/forged certificate).
- [ ] T7.3 **[docs-writer]** docs/COMPLIANCE.md (Mexico NOMs, LFPDPPP; covered vs needs legal review).
- [ ] T7.4 **[docs-writer]** docs/USER_MANUAL_ES.md and USER_MANUAL_EN.md, including a section for phones/tablets: enable access, install the certificate on Android, pair, revoke, router fixed-IP tip.

## Phase 8: Packaging and final review
- [ ] T8.1 **[release-engineer]** jpackage config + docs/PACKAGING.md (build on each target OS).
- [ ] T8.2 **[reviewer]** Full security review of the whole project, including the API and web app. Fix findings, re-review until PASS.
- [ ] T8.3 **[you + Claude]** Independent review of Phase 1, backup/restore and Phase 4B (TLS, pairing, sessions) by a stronger model or a security professional.
- [ ] T8.4 **[you]** Test restoring a backup on a clean machine, and run docs/MOBILE_TEST_CHECKLIST.md on a real Android phone and tablet. Do NOT use with real patients before both pass.
- [ ] T8.5 **[docs-writer]** Final checklist: implemented / pending / known risks.
