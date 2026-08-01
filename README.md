
# Ticket Booking App
 
A backend service for browsing events and booking seats, built with Spring Boot,
Spring Data JPA, and PostgreSQL.
 
## What this is
 
A REST API for a ticket booking system covering four core domain objects:
 
- **Event** — a bookable event (name, venue, city, date)
- **Seat** — a seat belonging to an event, with a price and status
- **Booking** — a user's reservation of a specific seat for a specific event
- **User** — an account that makes bookings
Currently implemented: full CRUD for `Event`, including pagination, sorting,
and filtering by city/date range. Seat and Booking CRUD, plus seat-locking
logic to prevent double-booking, are in progress (see Roadmap below).
 
## Why this exists
 
Built as a week-by-week learning project to practice a clean, layered Spring
Boot architecture end-to-end: entity modeling, DTO/entity separation with
MapStruct, validation, centralized error handling, pagination, and
environment-based configuration — the same patterns used in production
Spring Boot services, applied to a small, well-scoped domain.
 
## Tech stack
 
| Concern | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Mapping | MapStruct |
| Validation | Jakarta Bean Validation (+ one custom validator) |
| Boilerplate reduction | Lombok |
| Logging | SLF4J + Logback |
| Build tool | Maven |
 
## Architecture
 
Standard layered structure — a request flows: `Controller → Service → Repository → Database`,
with cross-cutting concerns (exception handling, logging, config) applied across all layers.
 
```
src/main/java/com/hk/ticketbooking/app/
├── controller/     REST endpoints, DTOs in/out only — never touches entities directly
├── service/        Business logic, transaction boundaries, entity <-> DTO mapping
├── repository/     Spring Data JPA repositories + dynamic query Specifications
├── model/          JPA entities and enums
├── dto/            Request/response DTOs (kept separate — never the same shape)
├── mapper/         MapStruct interfaces for entity <-> DTO conversion
├── validation/      Custom Bean Validation constraints
└── exception/       Custom exceptions + centralized @RestControllerAdvice handler
```
 
Design decisions worth knowing:
- Entities never cross the controller boundary — only DTOs do.
- Every relationship (`@OneToMany`/`@ManyToOne`/`@OneToOne`) has an explicit
  owning side and `fetch = FetchType.LAZY` set deliberately, not left to
  JPA defaults.
- All errors return a consistent `ApiError` shape (timestamp, status, message,
  path, field errors where applicable) via one centralized exception handler.
- Filtering on `Event` listing uses `Specification` rather than derived query
  methods, since filters are optional and combinable (city, date range, or
  neither).
## How to run
 
### Prerequisites
- Java 21
- Maven
- PostgreSQL running locally (or accessible via connection string)
### 1. Create the database
```sql
CREATE DATABASE ticket_booking;
```
 
### 2. Set environment variables (required for the `prod` profile only)
The `dev` profile uses hardcoded local defaults out of the box — no env vars
needed for local development. For `prod`:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/ticket_booking
export DB_USERNAME=postgres
export DB_USERNAME=your_password
```
 
### 3. Run with the dev profile
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Or, if running the packaged jar:
```bash
mvn clean package
java -jar target/app-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```
 
The app starts on `http://localhost:8080` by default.
 
### 4. Verify it's running
```bash
curl http://localhost:8080/api/events
```
Should return an empty paginated response on first run:
```json
{
    "content": [],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 0,
    "totalPages": 0,
    "first": true,
    "last": true
}
```
 
## API overview
 
### Events
 
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/events` | Create an event |
| `GET` | `/api/events/{id}` | Get a single event |
| `GET` | `/api/events` | List events — supports pagination, sorting, filtering |
| `PUT` | `/api/events/{id}` | Update an event |
| `DELETE` | `/api/events/{id}` | Delete an event |
 
**Listing query params:**
- `page`, `size` — pagination (defaults: page 0, size 10)
- `sort` — e.g. `?sort=eventDate,asc`, repeatable for multi-field sort
- `city` — exact match filter
- `fromDate`, `toDate` — ISO datetime, filters events within the range
Example:
```
GET /api/events?city=Bengaluru&fromDate=2026-08-01T00:00:00&page=0&size=5&sort=eventDate,asc
```
 
### Error responses
 
All errors return a consistent shape:
```json
{
    "timestamp": "2026-07-07T14:33:02.456",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed for one or more fields",
    "path": "/api/events",
    "fieldErrors": [
        { "field": "name", "message": "Event name must be between 3 and 100 characters" }
    ]
}
```
 
## Configuration profiles
 
| Profile | Purpose | Notes |
|---|---|---|
| `dev` | Local development | Verbose logging, `ddl-auto: update`, hardcoded local DB credentials |
| `prod` | Production | Quiet logging, `ddl-auto: validate`, credentials via env vars |
 
Activate with `--spring.profiles.active=<profile>` or the `SPRING_PROFILES_ACTIVE` env var.


## Caching

Redis-backed caching using the cache-aside pattern, applied to:

| Cache name | Data | TTL | Evicted on |
|---|---|---|---|
| `eventById` | Single event details | 30 min | Event update/delete |
| `eventCatalog` | Paginated/filtered event listings | 15 min | Any event create/update/delete |
| `seatsByEvent` | Seat list for an event | 5 min | Seat create/update/delete |

Live seat availability (`availableSeats` on event responses) is tracked separately via
an atomic Redis counter (`INCR`/`DECR`), intentionally decoupled from the TTL-based
caches above, since it must always reflect real-time state rather than a cached snapshot.

### Performance impact

Measured via `curl -w "%{time_total}"`, cold (post-`FLUSHALL`) vs warm cache, average of 20 requests:

| Endpoint | Cold (DB) | Warm (Redis) | Speedup |
|---|-----------|--------------|---------|
| `GET /api/events/{id}` | 127       | 46           | 81      |
| `GET /api/seats?eventId={id}` | 109       | 38           | 71s     |