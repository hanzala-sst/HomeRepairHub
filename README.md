# Home Repair Service Hub

Spring Boot Lab 02 REST API for managing **Customer Profiles** (`/api/profiles`) and **Repair Requests** (`/api/listings`) backed by PostgreSQL and Spring Data JPA.

## Tech Stack

- **Java**: 17 (`openjdk-17.0.2`)
- **Spring Boot**: 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Database**: PostgreSQL
- **Build Tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

---

## Setup & Database Instructions

### 1. Create the PostgreSQL Database

Create a database named `homerepair` in PostgreSQL:

```sql
CREATE DATABASE homerepair;
```

### 2. Configure Environment Variables

`src/main/resources/application.properties` reads all database connection settings from environment variables:

```properties
spring.application.name=Home Repair Service Hub

spring.datasource.url=${HR_DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Set the environment variables before running the application (PowerShell example):

```powershell
$env:JAVA_HOME = "C:\Users\Hanzala\.jdks\openjdk-17.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:HR_DB_URL = "jdbc:postgresql://localhost:5432/homerepair"
$env:DB_USERNAME = "<your-postgres-username>"
$env:DB_PASSWORD = "<your-postgres-password>"
```

Confirm Maven uses Java 17:

```powershell
.\mvnw.cmd -v
```

### 3. Run the Application

```powershell
.\mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080` (configurable via `--server.port`).

---

## DTO Design & Update Rules

### DTO Decisions

- Each resource has four dedicated DTOs in `edu.sst.homerepairservicehub.dto`:
  - `CustomerProfileCreateRequest`, `CustomerProfileReplaceRequest`, `CustomerProfilePatchRequest`, `CustomerProfileResponse`
  - `RepairRequestCreateRequest`, `RepairRequestReplaceRequest`, `RepairRequestPatchRequest`, `RepairRequestResponse`
- **No IDs in write DTOs**: Request DTOs never accept `id`; IDs are generated and preserved by JPA.
- **No nested entities**: `RepairRequest` write DTOs accept `ownerId`, and `RepairRequestResponse` returns `ownerId` rather than a nested `CustomerProfile`. Entities never leave the service/persistence layers.
- **Tag normalization**: `areaTags` and `categoryTags` are trimmed, lowercased, deduplicated, and blank entries are dropped before saving.

### PUT vs PATCH & Null-Handling Rules

- **PUT (`replace`)**: Full replacement of all editable fields (`name`, `email`, `description`, `areaTags` for profiles; `title`, `description`, `categoryTags`, `ownerId` for listings). Required text fields and `ownerId` must be present and valid (`400 Bad Request` otherwise). If a tag list is `null` on PUT, it is cleared to `[]`.
- **PATCH (`patch`)**: Partial update of only supplied (non-null) fields. An **explicit `null`** or omitted field leaves the existing stored value unchanged. If a field is provided as non-null, it is validated (e.g., non-blank string, valid email, valid `ownerId`).

### Error Status Codes

- `201 Created`: Successful `POST` creation
- `200 OK`: Successful `GET`, `PUT`, `PATCH`, or empty list/search (`[]`)
- `400 Bad Request`: Blank required fields (`name`, `email`, `title`, `description`), malformed email, missing `ownerId`, or blank `tag` query parameter
- `404 Not Found`: Missing profile/listing ID, or unknown `ownerId` on create/replace/patch/`by-owner`
- `409 Conflict`: Case-insensitive duplicate `email` on create, replace, or patch (keeping the same email on the same profile is allowed)

---

## API Endpoints & Sample Walkthrough

### Customer Profiles (`/api/profiles`)

| HTTP | Path | Controller Method | Status |
| --- | --- | --- | --- |
| `POST` | `/api/profiles` | `create` | `201` |
| `GET` | `/api/profiles` | `findAll` | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | `200` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200` |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200` |

#### Sample Request — Create Profile (`POST /api/profiles`)

```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "areaTags": ["north-district"]
}
```

#### Sample Response (`201 Created`)

```json
{
  "id": 1,
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "areaTags": ["north-district"]
}
```

### Repair Requests (`/api/listings`)

| HTTP | Path | Controller Method | Status |
| --- | --- | --- | --- |
| `POST` | `/api/listings` | `create` | `201` |
| `GET` | `/api/listings` | `findAll` | `200` |
| `GET` | `/api/listings/{id}` | `findById` | `200` |
| `PUT` | `/api/listings/{id}` | `replace` | `200` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200` |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200` |

#### Sample Request — Create Listing (`POST /api/listings`)

```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "categoryTags": ["plumbing"],
  "ownerId": 1
}
```

#### Sample Response (`201 Created`)

```json
{
  "id": 1,
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "categoryTags": ["plumbing"],
  "ownerId": 1
}
```

#### Sample Lookup Responses (`200 OK`)

- `GET /api/profiles/search?tag=north-district`:
  ```json
  [
    {
      "id": 1,
      "name": "Sam Patel",
      "email": "sam@example.test",
      "description": "Customer in North District",
      "areaTags": ["north-district"]
    }
  ]
  ```
- `GET /api/listings/search?tag=plumbing` and `GET /api/listings/by-owner/1`:
  ```json
  [
    {
      "id": 1,
      "title": "Leaking kitchen tap",
      "description": "Kitchen tap leaks at the base",
      "categoryTags": ["plumbing"],
      "ownerId": 1
    }
  ]
  ```

---

## Postman Collection

Import [`homerepair.postman_collection.json`](./homerepair.postman_collection.json) into Postman. It uses the `baseUrl` collection variable (`http://localhost:8080`) and covers all CRUD endpoints plus mixed-case tag search, no-match search, `400` invalid input, `404` missing record/owner, `409` duplicate email, `by-owner` for an existing owner and unknown owner, and single-field `PATCH` with explicit `null` preservation.

---

## Verification Results

All checks were run against local PostgreSQL 19 (`homerepair` database) with Java 17.0.2:

1. **Maven Test Suite (`.\mvnw.cmd test`)**:
   - `HomeRepairServiceHubApplicationTests.contextLoads` passed (`Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`).
2. **Sample Walkthrough & Full CRUD**:
   - `POST /api/profiles` (Sam Patel) -> `201 Created` (`id: 1`)
   - `POST /api/listings` (Leaking kitchen tap, `ownerId: 1`) -> `201 Created` (`id: 1`)
   - `GET /api/profiles`, `GET /api/profiles/1`, `GET /api/listings`, `GET /api/listings/1` -> `200 OK` with DTO fields only
   - `PUT /api/profiles/1` with `[" North-District ", "north-district", "central-district", "  "]` -> `200 OK` with normalized tags `["north-district", "central-district"]`
   - `PATCH /api/profiles/1` with `{"description": "Updated description for North District", "name": null}` -> `200 OK`, `name` remained `"Sam Patel"` while `description` updated
   - `PUT /api/listings/1` -> `200 OK`
   - `PATCH /api/listings/1` with `{"title": "Urgent: Leaking kitchen tap"}` -> `200 OK`, `description`, `categoryTags`, and `ownerId` preserved
3. **Tag Search & By-Owner Lookups**:
   - Mixed-case search `GET /api/profiles/search?tag=NoRtH-DiStRiCt` -> `200 OK` (1 match)
   - Mixed-case search `GET /api/listings/search?tag=PlUmBiNg` -> `200 OK` (1 match)
   - No-match searches (`tag=unknown-zone`, `tag=roofing`) -> `200 OK` (`[]`)
   - `GET /api/listings/by-owner/2` (existing owner with 0 listings) -> `200 OK` (`[]`)
   - `GET /api/listings/by-owner/99999` (unknown owner) -> `404 Not Found`
4. **Error Handling**:
   - Blank name / invalid email (`POST /api/profiles`), blank search tag (`GET /api/profiles/search?tag=%20%20`), blank title / missing `ownerId` (`POST /api/listings`) -> `400 Bad Request`
   - Missing profile (`GET /api/profiles/99999`) and missing listing (`GET /api/listings/99999`) -> `404 Not Found`
   - Duplicate email (`POST /api/profiles` with `SAM@EXAMPLE.TEST`) -> `409 Conflict`
5. **Restart Persistence**:
   - Stopped the Spring Boot process, restarted it against the same `homerepair` database, and queried `GET /api/profiles/1`, `GET /api/listings/1`, and `GET /api/listings/by-owner/1` -> all returned `200 OK` with the previously persisted state intact.
