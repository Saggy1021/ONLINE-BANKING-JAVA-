# Online Banking Full-Stack Application

A full-stack online banking web application built with **Java Spring Boot** (REST API + JWT authentication + JPA/SQL) and **React + Redux + Material UI** (Single Page Application).

## Features

- User registration and email verification (auto-verified in local development mode; configurable SMTP for production)
- JWT-based authentication (`POST /login`, `GET /logout`)
- Account creation (Checking, Savings, etc.) with generated account numbers
- Banking transactions:
  - Deposit funds
  - Withdraw funds
  - Transfer between accounts
  - Make beneficiary payments
- Real-time dashboard with total balance, account list, interactive Recharts visualization, and transaction history

## Technology Stack

- **Backend:** Java 17 (targets Java 8 bytecode), Spring Boot 2.7.15, Spring Data JPA, Spring Security Crypto (BCrypt), JJWT 0.11.5, Maven Wrapper (`mvnw`)
- **Database:** H2 (persistent local file DB in MySQL compatibility mode by default) & MySQL 8.0 (`mysql` profile / Docker Compose)
- **Frontend:** React 18, Redux + Redux Thunk, React Router v6, Material UI v5, Axios, Recharts, AlertifyJS

## System Architecture

```text
online-banking/
├── backend/                  # Spring Boot REST API (port 8070)
│   ├── src/main/java/        # Controllers, Models, Repositories, JWT & CORS config
│   ├── src/main/resources/   # application.properties, application-mysql.properties, schema.sql
│   ├── src/test/java/        # Integration tests (H2 in-memory)
│   └── Dockerfile
├── frontend/                 # React + Redux SPA (port 3000)
│   ├── src/config/api.js     # Centralized API_BASE_URL (REACT_APP_API_URL)
│   ├── src/components/       # Login, Register, Dashboard, Accounts, Transact, Chart
│   ├── src/redux/            # Actions, Reducers, Store
│   └── Dockerfile
├── .env.example              # Environment variable documentation
├── docker-compose.yml        # Full-stack Docker setup (MySQL + Backend + Frontend)
├── start.ps1                 # Windows one-command launcher
└── start.sh                  # Linux/macOS/Git Bash one-command launcher
```

## Prerequisites

- **Java:** JDK 17+ (`JAVA_HOME` configured)
- **Node.js:** v18+ (tested with v24.4.1) & npm
- **Optional:** Docker & Docker Compose (for containerized MySQL + full-stack run)

## Quick Start (One Command)

On Windows PowerShell:
```powershell
.\start.ps1
```

On macOS / Linux / Git Bash:
```bash
./start.sh
```

Then open:
- **Frontend:** http://localhost:3000
- **Backend API:** http://127.0.0.1:8070

## Manual Setup & Execution

### 1. Environment Variables
Copy `.env.example` to `.env` if customizing settings (database, JWT secret, SMTP, or API URL). By default, the backend uses a zero-setup persistent H2 database (`backend/data/demobank.mv.db`) and auto-verifies registered users for local development.

### 2. Backend
```bash
cd backend
./mvnw spring-boot:run
```
To run against MySQL instead of H2:
```bash
SPRING_PROFILES_ACTIVE=mysql DB_URL=jdbc:mysql://localhost:3306/demo_bank_v1 DB_USERNAME=root DB_PASSWORD=yourpassword ./mvnw spring-boot:run
```

### 3. Frontend
```bash
cd frontend
npm install --legacy-peer-deps
npm start
```

## Testing

### Backend Integration Tests
```bash
cd backend
./mvnw test
```

### Frontend Tests
```bash
cd frontend
npm test -- --watchAll=false
```

## Production Build & Docker Deployment

### Local Production Builds
```bash
# Backend JAR
cd backend && ./mvnw package

# Frontend static bundle
cd frontend && npm run build
```

### Docker Compose (MySQL + Backend + Frontend)
```bash
cp .env.example .env
# Edit .env with strong passwords and APP_JWT_SECRET
docker compose up --build -d
```

## Troubleshooting

- **Windows `mvnw.cmd` fails in paths with spaces or parentheses:** Use Git Bash (`bash ./mvnw ...`) or run `.\start.ps1`, which handles this automatically.
- **CORS errors:** Ensure `APP_CORS_ORIGINS` matches your frontend origin without a trailing slash (default: `http://localhost:3000,http://127.0.0.1:3000`).

## Licensing & Attribution

This project is derived from [Berko01/Advanced-Full-Stack-Project-With-Java-Spring-Boot-And-React-Redux-Online-Banking](https://github.com/Berko01/Advanced-Full-Stack-Project-With-Java-Spring-Boot-And-React-Redux-Online-Banking) by **@Berko01**.

> **Important Notice:** The original upstream repository does not include an explicit open-source `LICENSE` file. All original authorship belongs to `@Berko01`. Do not redistribute or publish this repository publicly without obtaining explicit license/permission from the original author.
