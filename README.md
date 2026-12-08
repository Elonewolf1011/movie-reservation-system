# Movie Reservation System

A backend REST API for a movie reservation service. Users can sign up, log in, browse movies and showtimes, pick seats and reserve them, and manage their reservations. Admins manage movies, screens and showtimes, promote other users to admin, and see reports on reservations, capacity and revenue.

Built for the roadmap.sh project: https://roadmap.sh/projects/movie-reservation-system

## Features

- **Authentication and roles**: sign up, log in, JWT access tokens, `USER` and `ADMIN` roles. The first admin is created from seed data, and only admins can promote other users to admin.
- **Movie management**: admins add, update and delete movies (title, description, genre, duration, poster URL). Anyone can browse movies, paged and filterable by genre.
- **Screens and seats**: creating a screen generates all its seats automatically (rows A to Z, numbered seats).
- **Showtime scheduling**: admins schedule a movie on a screen at a start time. The end time is calculated from the movie's duration, and two showtimes cannot overlap on the same screen. Back-to-back showtimes are allowed.
- **Seat reservation**: users see which seats are free for a showtime, choose seats, and book them. Overbooking is prevented (see Design decisions).
- **My reservations and cancellation**: users list their upcoming reservations and cancel their own upcoming ones. Cancelling frees the seats.
- **Admin reports**: all reservations (filter by status, movie and booking date, paged), capacity per showtime (booked, available, occupancy), and revenue per movie for a date range.
- **Clean errors**: consistent JSON errors with the right status codes (400, 401, 403, 404, 409).
- **API docs**: interactive Swagger UI with a login button for JWT tokens.

## Tech stack

| Area | Technology |
|---|---|
| Language and framework | Java 21, Spring Boot 4.2 |
| Database | MySQL 8.4 (run with Docker Compose) |
| Migrations | Flyway |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security, stateless JWT (jjwt 0.12), BCrypt password hashing |
| Validation | Jakarta Bean Validation |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Maven (wrapper included) |

## Getting started

### Prerequisites

- JDK 21
- Docker Desktop (for MySQL)

### Run it

```bash
# 1. Start MySQL (listens on localhost:3308)
docker compose up -d

# 2. Start the API (listens on http://localhost:8090)
./mvnw spring-boot:run          # Windows: .\mvnw spring-boot:run
```

On first start, Flyway creates the tables, and a seeder inserts a default admin, 10 sample movies and 12 screens (1142 seats). Seeding only runs when the tables are empty.

Open the API docs at **http://localhost:8090/swagger-ui.html**.

### Default admin (development only)

| Email | Password |
|---|---|
| `admin@movies.local` | `Admin@12345` |

### Configuration

| Setting | Default | Purpose |
|---|---|---|
| `JWT_SECRET` (environment variable) | a development key | Secret used to sign tokens. Set your own, at least 32 bytes, outside development |
| `ADMIN_PASSWORD` (environment variable) | `Admin@12345` | Password of the seeded admin |
| `app.jwt.expiration-ms` | `3600000` (1 hour) | Token lifetime |
| `app.seed.enabled` | `true` | Turn sample data seeding on or off |
| `server.port` | `8090` | API port |

## Using the API

### Authenticate

Register or log in to get a token, then send it as `Authorization: Bearer <token>`. In Swagger UI, use the **Authorize** button.

```bash
curl -X POST http://localhost:8090/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"ananya.rao@example.com","password":"Password@123","fullName":"Ananya Rao"}'

curl -X POST http://localhost:8090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ananya.rao@example.com","password":"Password@123"}'
```

### Browse and reserve

```bash
# Showtimes for a date (public)
curl "http://localhost:8090/api/showtimes?date=2026-12-20"

# Seat map for a showtime (public)
curl http://localhost:8090/api/showtimes/2/seats

# Reserve seats (needs a token)
curl -X POST http://localhost:8090/api/reservations \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"showtimeId":2,"seatIds":[1,2]}'

# My upcoming reservations, and cancel one
curl -H "Authorization: Bearer $TOKEN" http://localhost:8090/api/reservations/me
curl -X DELETE -H "Authorization: Bearer $TOKEN" http://localhost:8090/api/reservations/1
```

## API overview

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Sign up, returns a token |
| POST | `/api/auth/login` | Public | Log in, returns a token |
| GET | `/api/users/me` | Logged in | Current user |
| GET | `/api/movies` | Public | Movies, paged, optional `genre` filter |
| GET | `/api/movies/{id}` | Public | One movie |
| GET | `/api/showtimes` | Public | Showtimes, optional `movieId` and `date` |
| GET | `/api/showtimes/{id}/seats` | Public | Every seat of the showtime with availability |
| POST | `/api/reservations` | User | Reserve seats |
| GET | `/api/reservations/me` | User | My upcoming reservations |
| DELETE | `/api/reservations/{id}` | Owner | Cancel an upcoming reservation |
| POST, PUT, DELETE | `/api/admin/movies` | Admin | Add, update, delete movies |
| GET, POST | `/api/admin/screens` | Admin | List screens, create a screen with its seats |
| GET | `/api/admin/screens/{id}/seats` | Admin | Seat labels of a screen |
| POST, DELETE | `/api/admin/showtimes` | Admin | Schedule or remove a showtime |
| GET | `/api/admin/users` | Admin | List users |
| PUT | `/api/admin/users/{id}/promote` | Admin | Promote a user to admin |
| GET | `/api/admin/reports/reservations` | Admin | All reservations with filters, paged |
| GET | `/api/admin/reports/capacity` | Admin | Capacity and occupancy per showtime |
| GET | `/api/admin/reports/revenue` | Admin | Revenue per movie for a date range |

Status codes: `400` invalid input, `401` not logged in or token invalid or expired, `403` logged in without permission, `404` not found, `409` conflict (overlapping showtime, seats already booked, duplicate email).

## Data model

```
users ──< reservations >── showtimes >── movies
                │              │
                │              └──────── screens ──< seats
                └──< reservation_seats >─────────────┘
```

| Table | Purpose |
|---|---|
| `users` | Accounts with a role (`USER` or `ADMIN`) and a BCrypt password hash |
| `movies` | Title, description, genre, duration, poster URL |
| `screens` | A screen and its size (rows and seats per row) |
| `seats` | One row per physical seat, unique per screen, row and number |
| `showtimes` | A movie on a screen at a start and end time, with a price |
| `reservations` | A booking by a user for a showtime, with status `CONFIRMED` or `CANCELLED` and a total price |
| `reservation_seats` | The seats held by a reservation |

Schema changes are versioned migrations in `src/main/resources/db/migration`.

## Design decisions

**Preventing double booking.** Booking runs in a single transaction. The service first checks which seats are already taken and returns a clear `409` listing them. As the real guarantee, `reservation_seats` has a unique constraint on `(showtime_id, seat_id)`, so when two requests race for the same seat, the database accepts one and rejects the other, and the service turns that into a `409`.

**Cancellation.** A cancelled reservation stays as history with status `CANCELLED` and a cancel time. Its seat rows are deleted, which frees the seats for other users without fighting the unique constraint. Only the owner can cancel, and only before the showtime starts.

**Scheduling.** A showtime's end time is its start plus the movie's duration. A new showtime overlaps an existing one on the same screen if it starts before the other ends and ends after the other starts, so a show that starts exactly when another ends is allowed.

**Roles and tokens.** Tokens are stateless JWTs signed with HMAC. The user's role is read from the database on every request, so a promotion takes effect immediately. Wrong credentials give `401`, and a valid token without enough permission gives `403`.

**Money and reporting.** Prices use `BigDecimal`. Revenue counts only `CONFIRMED` reservations and is grouped by movie for a date range of booking dates. Lists use paging, and related data is loaded with entity graphs to avoid extra queries.

## Project structure

```
src/main/java/movie_reservation_system
├── auth        register, login, admin seeder
├── security    JWT service, filter, security rules
├── user        users and role promotion
├── movie       movies, public and admin controllers
├── screen      screens and seats
├── showtime    showtimes and the overlap rule
├── reservation seat map, booking, my reservations, cancel
├── report      admin reports
├── seed        sample data
├── config      OpenAPI configuration
└── common      exceptions and the global error handler
```

## Planned improvements

- Automated tests for the booking rules and the concurrent booking case
- Dockerfile so the API runs in a container next to MySQL
- CI workflow that builds and tests on every push
- Refresh tokens
