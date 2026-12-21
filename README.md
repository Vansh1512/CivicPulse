# CivicPulse – The Pulse of a Smarter City

**AI-Powered Urban Infrastructure Reliability & Preventive Maintenance Intelligence Platform**

CivicPulse aims to help cities improve infrastructure reliability through citizen reporting, infrastructure intelligence, preventive maintenance and data-driven decision-making.

## Module 01: Smart Infrastructure Issue Reporting

The first module provides a platform for citizens to report urban infrastructure problems with descriptions, photographs and geographical coordinates.

### Technology Stack

- Java 17
- Spring Boot 3.3.5
- Spring Data JPA
- PostgreSQL
- Flyway Database Migration
- React + TypeScript
- Vite
- Lucide React

### Features

- Submit infrastructure issue reports.
- Upload multiple photo attachments.
- Capture GPS coordinates.
- Enter the location address.
- Generate unique issue reference numbers.
- Retrieve all submitted issues.
- Retrieve an issue by ID or reference number.
- Filter issues by category.
- Store issue records and attachment metadata in PostgreSQL.

### Issue Categories

- ROAD_DAMAGE
- WATER_LEAKAGE
- DRAINAGE
- STREETLIGHT
- GARBAGE
- OTHER

### Backend API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/issues` | Submit an issue with photos |
| GET | `/api/v1/issues` | Retrieve all issues |
| GET | `/api/v1/issues/{id}` | Retrieve issue by ID |
| GET | `/api/v1/issues/number/{number}` | Retrieve issue by reference |
| GET | `/api/v1/issues/category/{category}` | Filter by category |

### Run Locally

**Prerequisites:** JDK 17+, Maven, PostgreSQL and Node.js.

#### 1. Backend

Configure your PostgreSQL connection in your local application configuration, then run:

```bash
cd backend
mvn spring-boot:run
```

Backend: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui/index.html

#### 2. Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend: http://localhost:5173

### Database

PostgreSQL stores issue records and attachment metadata. Flyway manages database migrations.

### Project Structure

```text
CivicPulse/
├── backend/
│   └── src/
├── frontend/
│   ├── src/
│   ├── index.html
│   └── package.json
├── .gitignore
└── README.md
```

### Development Status

- [x] Module 01 backend implementation
- [x] Database connection and migration
- [x] Issue submission API
- [x] Photo upload API
- [x] Issue retrieval APIs
- [x] API testing through Swagger UI
- [ ] Complete frontend integration and validation
- [ ] Authentication and authorization

### Future Vision

CivicPulse will progressively expand into infrastructure asset management, AI-powered issue classification, recurring failure detection, risk assessment, predictive maintenance, workforce optimization and urban infrastructure analytics.

---

**The Pulse of a Smarter City.**