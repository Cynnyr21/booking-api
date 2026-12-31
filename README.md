# Gym Booking API

![CI](https://github.com/Cynnyr21/booking-api/actions/workflows/ci.yml/badge.svg)

REST API that lets a gym create group classes (yoga, spinning, boxing…) and lets members book a spot, without ever overbooking a class.

The project is built iteratively with test-driven development (TDD) and a hexagonal architecture.

## Live demo

The API is deployed on Azure. Try it directly in your browser with Swagger UI:

https://booking-api.salmonplant-04e74790.northcentralus.azurecontainerapps.io/swagger-ui.html

The first request may take a few seconds while the application starts.

## Tech stack

- Java 21
- Spring Boot 4.2 (Web MVC, Validation, Data JPA)
- PostgreSQL 18 (Docker Compose), with Flyway migrations
- Maven (wrapper included)
- JUnit 5, Mockito, MockMvc, Testcontainers
- springdoc-openapi (Swagger UI)
- Azure (Container Apps, Database for PostgreSQL, Container Registry)

## Architecture

```
src/main/java/io/github/cynnyr21/gymbookingapi
├── api
│   ├── assembler
│   ├── dto
│   │   ├── gymclass
│   │   └── gymclasstype
│   └── exception
├── application
├── configuration
├── domain
│   ├── gymclass
│   ├── gymclasstype
│   └── shared
└── infrastructure
```

- The **domain** has no dependency on Spring or on the web layer.
- The **application** layer orchestrates the use cases.
- The **api** layer converts HTTP requests into domain types and maps exceptions to HTTP errors.
- The **infrastructure** layer implements the repositories defined by the domain and stores the data in PostgreSQL.
- The **domain** and the **DTOs** are organized by aggregate: one package per aggregate, plus `shared` for what several aggregates use.

## Getting started

### Prerequisites
- Java 21
- Docker

### Run the application
```bash
docker compose up -d
./mvnw spring-boot:run
```

### Run the tests
```bash
./mvnw clean verify
```
Docker must be running: the tests start their own PostgreSQL container with Testcontainers.

### API documentation

Once the application is running, the interactive documentation is available at:
http://localhost:8080/swagger-ui.html

## Endpoints

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/classes` | Create a class | `201 Created` + `Location` header |
| `GET` | `/classes` | List upcoming classes, sorted by start time | `200 OK` |
| `GET` | `/classes/{classId}` | Get one class | `200 OK` |
| `POST` | `/classes/{classId}/bookings` | Book a spot | `201 Created` |
| `DELETE` | `/classes/{classId}/bookings/{email}` | Cancel a booking | `204 No Content` |
| `POST` | `/class-types` | Create a class type | `201 Created` + `Location` header |
| `GET` | `/class-types` | List all class types | `200 OK` |
| `GET` | `/class-types/{classTypeId}` | Get one class type | `200 OK` |

### Create a class

```bash
curl -i -X POST http://localhost:8080/classes \
  -H "Content-Type: application/json" \
  -d '{"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"Sarah","room":"Studio 2","startTime":"2027-01-15T09:00","capacity":12}'
```

Response:

```json
{ "id": "7f3c2a10-1b4e-4c8a-9a2d-5e6f7a8b9c0d" }
```

### Get a class

```bash
curl -i http://localhost:8080/classes/7f3c2a10-1b4e-4c8a-9a2d-5e6f7a8b9c0d
```

### Filter upcoming classes

```bash
curl -i "http://localhost:8080/classes?classTypeId=3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70&coach=sarah&date=2027-01-15"
```

All filters are optional and can be combined. The coach filter ignores case, and an empty value means no filter.

Response:

```json
{
  "id": "7f3c2a10-1b4e-4c8a-9a2d-5e6f7a8b9c0d",
  "classType": {
    "id": "3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70",
    "name": "Yoga",
    "level": "BEGINNER",
    "durationMinutes": 60
  },
  "coach": "Sarah",
  "room": "Studio 2",
  "startTime": "2027-01-15T09:00",
  "capacity": 12,
  "spotsLeft": 12,
  "members": []
}
```

### Errors

Every error returns the same format:

```json
{ "error": "CLASS_NOT_FOUND", "description": "Gym class not found: 7f3c2a10-..." }
```

| Situation | Status | `error` |
|---|---|---|
| Missing or invalid field, malformed JSON, invalid id | `400` | `INVALID_REQUEST` |
| Class start time in the past | `400` | `CLASS_IN_THE_PAST` |
| Class does not exist | `404` | `CLASS_NOT_FOUND` |
| Member already booked this class | `409` | `ALREADY_BOOKED` |
| No spots left | `409` | `CLASS_FULL` |
| Class already started | `409` | `CLASS_ALREADY_STARTED` |
| Class type does not exist | `404` | `CLASS_TYPE_NOT_FOUND` |

## Roadmap

- [x] Create a class
- [x] Get a class
- [x] List upcoming classes
- [x] Book a spot
- [x] Cancel a booking
- [x] Persist data in a database
- [x] Create a class type
- [x] List class types
- [x] Get a class type
- [x] Link classes to a class type, with a room
- [x] Filter upcoming classes

## License

This project is licensed under the MIT License.