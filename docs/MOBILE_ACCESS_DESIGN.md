# Mobile/Tablet Access Design (read when your task touches api/ or web/)

## Concept
The clinic PC runs the desktop app (JavaFX) AND an embedded HTTPS server (package com.clinic.api).
Android phones/tablets use the browser (installable PWA) over the clinic Wi-Fi.
NOTHING sensitive is stored on the phone/tablet. Data stays in the encrypted DB on the PC.

## Decisions
1. Server is OPT-IN (off by default), started/stopped from the desktop Settings screen.
2. The DB key exists only in memory after the doctor unlocks the desktop app, so the server only works while the app is running AND unlocked. If the app locks, the server stops serving data (returns 503).
3. HTTPS only. No plain HTTP listener (not even a redirect). TLS 1.2+ (prefer 1.3).
4. Own local CA: generate a CA + server certificate (SAN = LAN IP and hostname). Export the CA .crt so it can be installed on each Android device (Settings > Security > Install certificate > CA certificate; path varies by vendor; a screen lock is required).
5. Bind only to the configured private LAN interface/address. Never 0.0.0.0 on a public interface. Never port-forward. Remote access only via an opt-in VPN later.
6. Device pairing: the desktop shows a one-time pairing code/QR (single use, 5 min expiry, rate limited). Each paired device gets a long random device token (store only its SHA-256 hash). Admin can list and revoke devices.
7. Login: username + password per user (same lockout rules as desktop). Request needs BOTH a valid device token and a valid user session.
8. Sessions: random 256-bit token, stored hashed, HttpOnly + Secure + SameSite=Strict cookie, short idle timeout (default 10 min), absolute timeout (default 8 h), CSRF token on every state-changing request.
9. Rate limiting per IP and per username; lockout shared with desktop login.
10. Authorization is enforced in the SERVICE layer (same services as desktop). The API never bypasses services or repositories.
11. Audit log entries for web actions include the device id and device name.
12. Security headers: Content-Security-Policy (self only, no inline scripts), X-Content-Type-Options, X-Frame-Options DENY, Referrer-Policy no-referrer, Cache-Control no-store on API responses. CORS: none (same-origin only; never wildcard).
13. Web frontend: plain HTML/CSS/vanilla JS (ES modules), mobile-first, NO CDN or external resources (works offline from the internet), bundled in resources/web. Spanish + English.
14. PWA: manifest + service worker that caches STATIC assets only. The service worker must NEVER cache API responses or PDFs. Show a friendly "clinic computer unreachable" screen when offline.
15. Not exposed on mobile: backup/restore, user management, device management, settings, audit log, database export. These stay desktop-only.
16. Errors: JSON {code, message} with user-safe text. Never stack traces, SQL, or internal paths.
17. Limits: max request body size, max upload size, request timeouts.

## Mobile screens (v1)
Login/pairing, patient search + detail, day agenda + create/edit appointment, consultation (DOCTOR only), prescriptions (create/view/PDF; DOCTOR only), read-only patient timeline.

## Role matrix (server-enforced)
- ADMIN: patients, appointments, device management (desktop only), no clinical notes unless also DOCTOR.
- DOCTOR: everything clinical, prescriptions.
- ASSISTANT: patients + appointments only. 403 on consultations, prescriptions, clinical history.
