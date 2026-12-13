# Clinic Management System: Project Rules (read first, every session)

Offline desktop app for a doctor: patients, doctors, appointments, clinical history, prescriptions (PDF).
Full spec: docs/SPEC.md (read ONLY the section your task needs). Task list: docs/TASKS.md.

## Stack (fixed)
Java 21, Maven, JavaFX 21 (FXML+CSS), embedded Javalin (HTTPS API for Android phones/tablets), SQLite+SQLCipher (sqlite-jdbc-crypt, Willena), HikariCP,
Flyway, Argon2id (argon2-jvm), AES-256-GCM, OpenPDF, ZXing, SLF4J+Logback, JUnit 5, Mockito, TestFX.

## Packages (base: com.clinic)
domain, repository, service, security, ui, api, pdf, backup, config, audit  (web app files: resources/web)

## Hard rules
1. Layers: ui (JavaFX) and api (HTTPS REST) -> service -> repository -> db. UI/API never touch repositories. No heavy ORM.
2. ALL SQL via PreparedStatement. Never concatenate SQL.
3. NEVER log patient data, passwords, keys, or diagnoses.
4. Passwords/keys are char[]/byte[]; zero them after use. Keys are never written to disk.
5. Field-level AES-256-GCM (random IV per value) for diagnosis, notes, allergies.
6. Clinical records are never physically deleted: soft delete or new version.
7. No internet calls, no telemetry. The only network feature is the opt-in LAN HTTPS server (see docs/MOBILE_ACCESS_DESIGN.md): HTTPS only, device pairing + user login, roles enforced in services, no patient data stored on mobile devices.
8. Users see friendly messages, never stack traces.
9. UI text goes in resource bundles (es + en). No hardcoded strings.
10. Every class gets a unit test. Security and prescription logic need >= 80% coverage.

## Working method (important: small context window)
- Do exactly ONE task from docs/TASKS.md per session. Do not start the next one.
- Before coding: read AGENTS.md, your task, and only the files you must change.
- Write small files (< 300 lines). Prefer many small classes over one big one.
- Finish with: `mvn -q test`. Fix failures. Then tick the task box in docs/TASKS.md.
- Final reply format: (1) files created/changed, (2) how to run/test, (3) open issues.
- If the spec is ambiguous or a decision contradicts the spec, ASK the user. Do not guess.
- Do not invent library APIs. If unsure, check the dependency's docs or existing code.
