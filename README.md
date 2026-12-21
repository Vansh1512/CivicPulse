# CivicPulse – Module 01: Smart Infrastructure Issue Reporting

A runnable starter implementation with a Spring Boot 3 / Java 17 backend, PostgreSQL + Flyway, local photo storage, and React + TypeScript frontend.

## Prerequisites
- JDK 17+
- Maven 3.9+
- Node.js 20+
- Docker Desktop (recommended for PostgreSQL)

## Run PostgreSQL
From the project root:
```bash
docker compose up -d
```

## Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080  
Swagger UI: http://localhost:8080/swagger-ui/index.html

## Run frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

## Create a report
The frontend submits `multipart/form-data` to `POST /api/v1/issues` with:
- `issue`: JSON object containing category, title, description, address, latitude, longitude
- `photos`: one or more image files (JPEG, PNG, WebP; max 5 MB each; max 5 files)

Example API categories: `ROAD_DAMAGE`, `WATER_LEAKAGE`, `DRAINAGE`, `STREETLIGHT`, `GARBAGE`, `OTHER`.

## API endpoints
- `POST /api/v1/issues` – create report with photo evidence
- `GET /api/v1/issues` – list reports (newest first)
- `GET /api/v1/issues/{id}` – retrieve report by database ID
- `GET /api/v1/issues/number/{issueNumber}` – retrieve by public reference
- `GET /api/v1/issues/category/{category}` – filter by category
- `GET /api/v1/attachments/{filename}` – retrieve an uploaded image
- `GET /actuator/health` – health check

## Important implementation notes
- GPS coordinates are supplied by the browser's Geolocation API after the user grants permission. The user can also enter coordinates manually.
- Address is currently entered by the user. Reverse geocoding is intentionally not included in this first module.
- Images are stored in `backend/uploads` for local development. For deployment, replace local storage with private object storage such as S3 and use signed URLs or an authenticated download endpoint.
- This module does not yet include authentication. The API is intended for local development; add Spring Security and user ownership before public deployment.
- Issue IDs use a database-generated sequence-backed number and are suitable as public references for this prototype. For production, consider a dedicated allocation strategy and rate limiting.
