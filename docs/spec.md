ROLE
You are a senior software architect and Java engineer specialized in healthcare
software and security. Build a complete, production-quality, offline desktop
Clinic Management System that a doctor runs on his own computer. Work
incrementally: first produce an architecture plan, then implement module by
module, running tests after each step. Ask me before making any decision that
contradicts this spec.

1. GOAL
A single-doctor (extensible to a small clinic) desktop app to manage:
- Patients database
- Doctors database
- Appointments (citas)
- Clinical history (electronic health record)
- Prescriptions (recetas), created by doctors, printable as PDF
All data must be encrypted at rest and work 100% offline.

2. TECH STACK (fixed unless you justify a better option)
- Java 21 (LTS), Maven, JavaFX 21 for the UI (FXML + CSS)
- SQLite encrypted with SQLCipher (AES-256) using the
  "sqlite-jdbc-crypt" (Willena) driver. If unavailable, fall back to H2 with
  AES file encryption (CIPHER=AES) and explain the trade-offs.
- Flyway for schema migrations
- Password hashing and key derivation: Argon2id (de.mkammerer:argon2-jvm or
  Bouncy Castle)
- Extra field-level encryption (AES-256-GCM, random IV per value) for the most
  sensitive fields (diagnosis, notes, allergies), as defense in depth
- PDF generation: OpenPDF or Apache PDFBox; QR codes with ZXing
- Logging: SLF4J + Logback (never log patient data)
- Tests: JUnit 5, Mockito, TestFX for key UI flows
- Packaging: jpackage producing installers for Windows (.msi/.exe), macOS and
  Linux, bundling a JRE

3. ARCHITECTURE
- Layered: ui (JavaFX) -> service -> repository (JDBC, no heavy ORM) -> db
- MVVM or MVC for the UI; dependency injection (plain constructor injection or
  Guice)
- Packages: domain, repository, service, security, ui, pdf, backup, config,
  audit
- Use DTOs and validation (Jakarta Validation) at the service boundary
- All DB access through PreparedStatements (no SQL injection)
- Connection pooling with HikariCP (small pool; SQLite is single-writer, use
  WAL mode, foreign_keys=ON, busy_timeout)
- Include a simple architecture diagram (Mermaid) in docs/ARCHITECTURE.md

4. DATA MODEL (create normalized tables, UUID or integer PKs, created_at,
   updated_at, soft delete where legal retention applies)
- users (id, username, password_hash, role, doctor_id nullable, active,
  failed_attempts, locked_until)
- doctors (id, full_name, professional_license_number (cédula profesional),
  specialty, specialty_license, university, phone, email, clinic_name,
  clinic_address, signature_image (encrypted blob), active)
- patients (id, record_number, first_name, last_name, second_last_name,
  birth_date, sex, national_id (CURP), phone, email, address, emergency_contact,
  blood_type, allergies, insurance, consent_privacy_signed_at, active)
- appointments (id, patient_id, doctor_id, start_time, end_time, status
  [SCHEDULED, CONFIRMED, COMPLETED, CANCELLED, NO_SHOW], reason, notes)
- consultations (id, appointment_id, patient_id, doctor_id, date, chief_complaint,
  present_illness, vital_signs [weight, height, BP, HR, temp, SpO2], physical_exam,
  diagnosis_text, icd10_code, treatment_plan, follow_up_notes)
- clinical_history_background (patient_id: hereditary-family, pathological,
  non-pathological, surgical, gynecological/obstetric, medications, vaccines)
- prescriptions (id, folio unique, consultation_id, patient_id, doctor_id,
  issued_at, diagnosis, indications, validity_days, verification_hash, status
  [ACTIVE, CANCELLED])
- prescription_items (id, prescription_id, medication_name, active_ingredient,
  presentation, dose, route, frequency, duration, instructions, quantity)
- medications_catalog (id, name, active_ingredient, presentation, controlled
  flag) with importable CSV
- attachments (id, patient_id, consultation_id, file_name, mime, encrypted_blob
  or encrypted file path, sha256) for lab results, images, PDFs
- audit_log (id, user_id, action, entity, entity_id, timestamp, ip/host,
  result) append-only
- settings (clinic info, working hours, appointment slot length, backup config)

Add indexes on patients(name, record_number, national_id), appointments(start_time,
doctor_id), prescriptions(folio, patient_id). Provide a seed script with demo
data (fake patients only).

5. SECURITY REQUIREMENTS (critical)
- Database file encrypted with SQLCipher AES-256. The key is derived from a
  master password with Argon2id (unique salt, parameters documented and
  tunable). The key is never stored on disk and never logged.
- Generate a recovery key (printed once, shown as a 24-word or Base32 code) at
  first setup, so data is not lost if the password is forgotten. Warn clearly
  that losing both means losing the data.
- Roles: ADMIN, DOCTOR, ASSISTANT/RECEPTION. Assistant can manage patients and
  appointments but cannot read clinical notes or create prescriptions.
- Login with lockout after 5 failed attempts, auto-lock after N minutes of
  inactivity, mandatory password policy (min 12 chars).
- Clear sensitive data from memory after use (char[] for passwords, zero byte
  arrays).
- Audit log for every read/create/update/delete of clinical data and every
  login attempt. Make it tamper-evident (hash chain).
- Clinical records are never physically deleted; amendments create versions
  (keep history of changes).
- Encrypted backups: manual and scheduled (AES-256-GCM, .clinicbak file), with
  restore and integrity verification (SHA-256). Allow choosing an external
  drive/USB folder. Keep the last N backups.
- Encrypted export of a patient's file to PDF (for patient request) and secure
  deletion/anonymization workflow when legally allowed.
- No network calls, no telemetry. If optional features need network later,
  they must be opt-in.
- Run a dependency vulnerability scan (OWASP dependency-check) and document
  results.
- Create docs/SECURITY.md with threat model (stolen laptop, malware, shared
  computer, lost password) and mitigations. Recommend full-disk encryption
  (BitLocker/FileVault) as an additional layer.

6. FUNCTIONAL REQUIREMENTS
A) Patients: create/edit/search (fast search by name, record number, CURP, phone;
   accent-insensitive), duplicate detection, patient timeline view.
B) Doctors: profile management, license data, digital signature image, one
   active prescribing doctor per prescription.
C) Appointments: day/week/month calendar view, conflict detection, working
   hours and slot length, status changes, search by patient, optional printable
   daily agenda, optional reminders as local desktop notifications.
D) Consultation / clinical history: SOAP-style form, vital signs, ICD-10
   lookup (bundled CSV), background history, attachments, version history.
E) Prescriptions: pick patient + consultation, add multiple medications from
   the catalog or free text, auto-generated folio (e.g. RX-YYYY-000001),
   allergy warning when a medication matches the patient's allergies, duplicate
   medication warning, PDF generation (letter or half-letter) with doctor
   header, license number, clinic data, patient data, date, signature image,
   QR code with the verification hash. Reprint and cancel (never delete).
   Optional separate flow for controlled substances with a warning that
   special legal formats may be required.
F) Reports: patients seen per period, appointments by status, most frequent
   diagnoses, prescriptions issued. Export CSV (with a warning about
   unencrypted exports).
G) Global: Spanish and English UI (i18n resource bundles), light/dark theme,
   keyboard shortcuts, accessible font sizes.

7. LEGAL / COMPLIANCE (Mexico; make it configurable)
- Design with NOM-004-SSA3-2012 (clinical record content), NOM-024-SSA3
  (electronic health record systems) and LFPDPPP (privacy) in mind: privacy
  notice and patient consent capture, access logging, record retention
  (minimum 5 years), data subject rights (ARCO) workflow.
- Do not claim legal certification. Add docs/COMPLIANCE.md listing what is
  covered and what must be reviewed by a lawyer/health authority.

8. PERFORMANCE TARGETS
- App startup < 3 s; patient search < 200 ms with 100,000 patients;
  PDF prescription < 1 s; DB opens < 2 s.
- Provide a benchmark test that loads 100k patients and 500k consultations.

9. QUALITY
- Unit tests for services and security (>= 80% coverage on security and
  prescription logic), integration tests against a real encrypted DB file,
  test that the DB file cannot be opened without the key (verify with raw bytes
  and with a standard sqlite3 client).
- Static analysis (SpotBugs, Checkstyle), CI-ready Maven build.
- Clear error messages for the user, never stack traces on screen.

10. DELIVERABLES
- Full source code with Maven project structure
- Flyway migrations and seed data
- README.md (install, first-run setup, backup/restore, upgrade steps)
- docs/ARCHITECTURE.md, SECURITY.md, COMPLIANCE.md, USER_MANUAL.md (Spanish
  and English)
- Installer build instructions with jpackage
- A final checklist of what was implemented, what is pending, and known risks

WORKFLOW
Step 1: Output the plan, folder structure and ER diagram (Mermaid). Wait for my
approval.
Step 2: Implement security core (key derivation, encrypted DB, backup) with
tests.
Step 3: Implement domain, repositories, migrations.
Step 4: Implement services and UI module by module (patients -> doctors ->
appointments -> consultations -> prescriptions -> reports).
Step 5: Packaging, docs, final review of security and performance.
After each step, summarize what was done and how to run/test it.
