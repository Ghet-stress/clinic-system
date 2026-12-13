# Architecture — Clinic Management System

## Layer Diagram

```mermaid
graph TB
    subgraph ui["ui (JavaFX desktop)"]
        U[FXML Views + CSS]
        M[ViewModel / MVC controllers]
        IB[Input Bindings / Validation]
        U --> M
        M --> IB
    end

    subgraph api["api (embedded Javalin HTTPS)"]
        R[Routes]
        AM[Auth Middleware]
        AH[Error Handler + Headers]
        R --> AM
        AM --> AH
    end

    subgraph svc["service"]
        AS[AuthService]
        UPS[UserService]
        DS[DoctorService]
        PTS[PatientService]
        ATS[AppointmentService]
        CS[ConsultationService]
        PS[PrescriptionService]
        SRS[ReportService]
        BAS[BackupService]
        PRS[PrivacyService]
        ATTS[AttachmentService]
    end

    subgraph repo["repository"]
        UR[UserRepository]
        DR[DoctorRepository]
        PR[PatientRepository]
        AR[AppointmentRepository]
        CRS[ConsultationRepository]
        BGR[BackgroundRepository]
        PSR[PrescriptionRepository]
        MCR[MedicationCatalogRepository]
        ATDR[AttachmentRepository]
        SR[SettingsRepository]
    end

    subgraph db["database (SQLite + SQLCipher)"]
        flyway[Flyway migrations]
        secDB[(Encrypted DB file)]
        flyway --> secDB
    end

    subgraph security["security"]
        KD[KeyDerivation]
        FC[FieldCipher]
        RK[RecoveryKey]
        ED[EncryptedDatabase]
        PP[PasswordPolicy]
        LAT[LoginAttemptTracker]
        SMgr[SessionManager]
        AC[AccessControl]
        AL[AuditLogger]
    end

    subgraph util["config / audit / pdf / backup"]
        CFG[DB Config / HikariCP]
        AUDIT[Audit chain storage]
        PDF[PDF generator (OpenPDF + ZXing)]
        BAK[Encrypted .clinicbak handler]
    end

    %% Flow: UI → Service → Repository → DB
    M --> AS
    M --> PTS
    M --> ATS
    M --> CS
    M --> PS
    M --> SRS
    M --> BAS

    R --> AS
    R --> PTS
    R --> ATS
    R --> CS
    R --> PS

    AS --> KD
    AS --> LAT
    AS --> SMgr
    AS --> AL

    UPS --> AC
    DS --> AC
    PTS --> AC
    ATS --> AC
    CS --> AC
    PS --> AC
    SRS --> AC
    BAS --> AC

    UR --> CFG
    DR --> CFG
    PR --> CFG
    AR --> CFG
    CRS --> CFG
    BGR --> CFG
    PSR --> CFG
    MCR --> CFG
    ATDR --> CFG
    SR --> CFG

    %% Security sits alongside every layer
    KD -.-> secDB
    FC -.-> CR
    FC -.-> PSR
    RK -.-> ED
    ED -.-> CFG
    AL --> AUDIT
    PDF --> PS
    BAK --> BAS
```

## Package Responsibilities

| Package | Responsibility |
|---|---|
| `com.clinic.domain` | Domain records/POJOs (User, Doctor, Patient, etc.), enums (Role, AppointmentStatus, etc.) |
| `com.clinic.repository` | JDBC data access via PreparedStatement. One class per entity. Soft-delete helpers where required by law. |
| `com.clinic.service` | Business logic: CRUD orchestration, duplicate detection, conflict checks, audit recording, encryption of sensitive fields. DTOs enter here. |
| `com.clinic.security` | Key derivation (Argon2id), field-level AES-256-GCM cipher, recovery key, password policy, login lockout, session management, access control, audit hash chain. |
| `com.clinic.ui` | JavaFX FXML controllers, ViewModels, input validators, i18n resource loaders, theme switcher, error-dialog helper. |
| `com.clinic.api` | Javalin route handlers, auth middleware, JSON error mapper, security headers for the embedded HTTPS server. |
| `com.clinic.pdf` | Prescription PDF (OpenPDF + ZXing QR), patient file export PDF. |
| `com.clinic.backup` | Encrypted `.clinicbak` create/verify/restore operations. |
| `com.clinic.config` | HikariCP DataSource factory, Flyway runner, DB pragmas configuration. |
| `com.clinic.audit` | Tamper-evident audit log storage and verification (hash chain). |

## ER Diagram

```mermaid
erDiagram
    users {
        INTEGER id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR role
        INTEGER doctor_id FK
        BOOLEAN active
        INTEGER failed_attempts
        TIMESTAMP locked_until
    }

    doctors {
        INTEGER id PK
        VARCHAR full_name
        VARCHAR professional_license_number UK
        VARCHAR specialty
        VARCHAR specialty_license
        VARCHAR university
        VARCHAR phone
        VARCHAR email
        VARCHAR clinic_name
        VARCHAR clinic_address
        BLOB signature_image
        BOOLEAN active
    }

    patients {
        INTEGER id PK
        VARCHAR record_number UK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR second_last_name
        DATE birth_date
        VARCHAR sex
        VARCHAR national_id UK
        VARCHAR phone
        VARCHAR email
        VARCHAR address
        VARCHAR emergency_contact
        VARCHAR blood_type
        VARCHAR allergies
        VARCHAR insurance
        TIMESTAMP consent_privacy_signed_at
        BOOLEAN active
    }

    appointments {
        INTEGER id PK
        INTEGER patient_id FK
        INTEGER doctor_id FK
        TIMESTAMP start_time
        TIMESTAMP end_time
        VARCHAR status
        VARCHAR reason
        VARCHAR notes
    }

    consultations {
        INTEGER id PK
        INTEGER appointment_id FK
        INTEGER patient_id FK
        INTEGER doctor_id FK
        TIMESTAMP date
        VARCHAR chief_complaint
        VARCHAR present_illness
        REAL weight
        REAL height
        VARCHAR blood_pressure
        INTEGER heart_rate
        REAL temperature
        REAL spo2
        VARCHAR physical_exam
        VARCHAR diagnosis_text_encrypted
        VARCHAR icd10_code
        VARCHAR treatment_plan_encrypted
        VARCHAR follow_up_notes_encrypted
    }

    clinical_history_background {
        INTEGER patient_id PK, FK
        VARCHAR hereditary_family
        VARCHAR pathological
        VARCHAR non_pathological
        VARCHAR surgical
        VARCHAR gynecological_obstetric
        VARCHAR medications
        VARCHAR vaccines
    }

    prescriptions {
        INTEGER id PK
        VARCHAR folio UK
        INTEGER consultation_id FK
        INTEGER patient_id FK
        INTEGER doctor_id FK
        TIMESTAMP issued_at
        VARCHAR diagnosis_encrypted
        VARCHAR indications_encrypted
        INTEGER validity_days
        VARCHAR verification_hash
        VARCHAR status
    }

    prescription_items {
        INTEGER id PK
        INTEGER prescription_id FK
        VARCHAR medication_name
        VARCHAR active_ingredient
        VARCHAR presentation
        VARCHAR dose
        VARCHAR route
        VARCHAR frequency
        VARCHAR duration
        VARCHAR instructions
        INTEGER quantity
    }

    medications_catalog {
        INTEGER id PK
        VARCHAR name
        VARCHAR active_ingredient
        VARCHAR presentation
        BOOLEAN controlled
    }

    attachments {
        INTEGER id PK
        INTEGER patient_id FK
        INTEGER consultation_id FK
        VARCHAR file_name
        VARCHAR mime
        VARCHAR encrypted_blob_or_path
        VARCHAR sha256
    }

    audit_log {
        INTEGER id PK
        INTEGER user_id FK
        VARCHAR action
        VARCHAR entity
        VARCHAR entity_id
        TIMESTAMP timestamp
        VARCHAR ip_host
        VARCHAR result
    }

    settings {
        INTEGER id PK
        VARCHAR clinic_info
        VARCHAR working_hours
        INTEGER slot_length_minutes
        VARCHAR backup_config
    }

    users ||--o{ doctors : "references"
    patients ||--o{ appointments : ""
    doctors ||--o{ appointments : ""
    patients ||--o| consultations : ""
    appointments ||--o| consultations : ""
    doctors ||--o{ consultations : ""
    patients ||--o| clinical_history_background : ""
    consultations ||--o{ prescriptions : ""
    patients ||--o{ prescriptions : ""
    doctors ||--o{ prescriptions : ""
    prescriptions ||--o{ prescription_items : ""
    patients ||--o{ attachments : ""
    consultations ||--o{ attachments : ""
    users }o--|| audit_log : ""
```

## Key Design Decisions

1. **No heavy ORM** — All DB access is plain JDBC + PreparedStatement to keep the dependency graph small and avoid leaking patient data into debug logs.
2. **Service enforces roles** — Every service method checks `AccessControl` before delegating to a repository. The UI/API layers never call repositories directly.
3. **Defense in depth for sensitive fields** — The database is encrypted with SQLCipher AES-256 at rest, AND individual diagnosis/notes/allergy fields are further encrypted with per-value random IV AES-256-GCM.
4. **Clinical records immutable** — No physical deletes on consultations or clinical history background. Amendments create new versions; status flags handle cancellations.
5. **API shares services** — The Javalin REST layer calls the same `service` classes as the JavaFX UI to guarantee consistent business rules regardless of client.
