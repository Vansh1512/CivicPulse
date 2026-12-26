# CivicPulse – Module 01: Issue Reporting + Role-Based Authentication

## Stack confirmed in this project
- Java 17 / Spring Boot 3.3.5
- Spring Security + JWT bearer authentication
- PostgreSQL 16 + Flyway migrations
- React + TypeScript + Vite
- Local photo storage for development

## Roles and account creation
- `CITIZEN`: public self-registration through `/api/v1/auth/register`.
- `MUNICIPAL_ADMIN`: bootstrapped on first backend startup from environment configuration.
- `DEPARTMENT_OFFICER`: created by a Municipal Administrator.
- `FIELD_WORKER`: created by a Department Officer, limited to that officer's department name.

All four roles use `/api/v1/auth/login`. Employee creation is authenticated and role-checked by the backend. The browser cannot choose an employee role during public registration.

## Run PostgreSQL
From the project root:
```bash
docker compose up -d
```

## Configure the initial administrator (do this before first run)
Set these environment variables in the terminal or IDE run configuration:
- `CIVICPULSE_ADMIN_NAME`
- `CIVICPULSE_ADMIN_EMAIL`
- `CIVICPULSE_ADMIN_PASSWORD` (use a unique strong password)
- `CIVICPULSE_JWT_SECRET` (at least 32 bytes; use a long random secret)

Development defaults exist in `application.yml` for local testing only. Do not use them in a deployed environment. The bootstrap account is created only if that email does not already exist. If the default account was already created, changing the environment variable does not reset its password.

## Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080

## Run frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

## Authentication API
- `POST /api/v1/auth/register` – citizen registration.
- `POST /api/v1/auth/login` – common login; returns JWT and user profile.
- `GET /api/v1/users/me` – authenticated current profile.
- `POST /api/v1/users/employees` – admin creates an officer; officer creates a field worker.
- `GET /api/v1/users/employees` – administrator employee listing.

Send `Authorization: Bearer <token>` for protected endpoints. JWT expiry defaults to one hour. Passwords are stored using BCrypt.

## Issue reporting integration
- `POST /api/v1/issues` – authenticated citizens create reports with multipart issue JSON and photos.
- `GET /api/v1/issues` – citizens receive only their own reports; Municipal Administrators receive all reports.
- `GET /api/v1/issues/{id}` and `/number/{number}` – citizens can only retrieve their own reports.
- Photo uploads remain limited to JPEG, PNG and WebP, max 5 MB each and max 5 photos.

The Citizen Dashboard reuses the existing issue form and loads the citizen's own reports. Existing V1 issue rows remain in the database; because they predate user ownership, their `reported_by_user_id` stays null and they are not shown in a citizen's personal report list.

## Current scope / next security work
This is an initial integrated authentication baseline, not a production certification. Email OTP verification, password reset, mandatory first-login password change, login throttling, refresh-token rotation/revocation, audit events, department normalization, officer-to-issue routing, and field-worker task assignment/status workflows still need implementation. JWT is stored in `sessionStorage` for this frontend prototype; a production deployment should prefer secure HttpOnly cookies or an equivalent hardened token strategy.

Photo files are stored locally in `backend/uploads`; use private object storage and authenticated/signed downloads for production.
