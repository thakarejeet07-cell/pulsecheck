# PulseCheck

A full-stack website and API monitoring platform. Users add the URLs they care about, and PulseCheck checks them automatically and reports whether they are UP, DOWN or DEGRADED.

> **Status:** Week 1 of a 30-day build is complete (backend foundation and authentication). The monitoring engine, React dashboard, real-time updates and email alerts are next.

## Tech stack

- Java 21, Spring Boot
- Spring Data JPA + Hibernate
- PostgreSQL
- Spring Security + JWT
- Maven
- Planned: React + Tailwind, Spring Scheduler, WebSocket, Docker

## What works today

- User registration with BCrypt password hashing
- Login that returns a JWT token
- A security filter that checks the token on every request
- Add, list, view and delete monitored websites
- Each user can only see and delete their own websites
- Input validation and one consistent JSON format for errors

## API

| Method | URL | Needs token | Description |
|---|---|---|---|
| GET | `/api/health` | No | Check the app is running |
| POST | `/api/auth/register` | No | Create an account |
| POST | `/api/auth/login` | No | Log in and get a token |
| POST | `/api/websites` | Yes | Add a website |
| GET | `/api/websites` | Yes | List your websites |
| GET | `/api/websites/{id}` | Yes | View one of your websites |
| DELETE | `/api/websites/{id}` | Yes | Delete one of your websites |

Send the token in the header: `Authorization: Bearer <token>`

## Run it locally

1. Install Java 21 and PostgreSQL.
2. Create an empty database named `pulsecheck_db`.
3. Create the file `src/main/resources/application-local.properties` (it is ignored by Git) with:

```properties
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
jwt.secret=YOUR_BASE64_SECRET
```

4. Generate a secret (PowerShell):

```powershell
$b = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

5. Run `PulsecheckApplication`. The API starts on `http://localhost:8080`.

## Project structure

```
com.pulsecheck
├── config        password encoder, security rules
├── controller    REST endpoints
├── dto           request and response objects
├── entity        database tables
├── exception     custom errors and global error handler
├── repository    database access
├── security      JWT creation and checking
└── service       business logic
```

## Roadmap

- [x] Week 1: backend foundation and authentication
- [ ] Week 2: monitoring engine (scheduler, response times, history)
- [ ] Week 3: React dashboard
- [ ] Week 4: real-time updates, alerts, email, tests, Docker
- [ ] Deployment