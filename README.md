# RentVideo

RentVideo is a Spring Boot REST API for a small online video rental system. It uses MySQL, Flyway, Spring Data JPA, BCrypt passwords, and stateless JWT authentication.

## Requirements

- Java 17+
- Docker (recommended for MySQL)
- Maven 3.9+, or the included Maven wrapper

## Run locally

Start MySQL:

```bash
docker compose up -d
```

If host port 3306 is already occupied, set `MYSQL_PORT` (for example, `MYSQL_PORT=3307`) and update the port in `DB_URL` to match.

Start the API:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell, use `./mvnw.cmd spring-boot:run`. The default database credentials match `compose.yaml`. Override them with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

For any non-development deployment, set `JWT_SECRET` to a Base64-encoded random secret whose decoded value is at least 32 bytes. The development fallback is deliberately not suitable for production.

## Authentication

Registration is public. The `role` field accepts `CUSTOMER` or `ADMIN` and defaults to `CUSTOMER` when omitted, as required by the assignment.

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@example.com","password":"strong-pass","firstName":"Ada","lastName":"Lovelace"}'
```

Login uses HTTP Basic credentials and returns a JWT:

```bash
curl -X POST http://localhost:8080/auth/login \
  -u customer@example.com:strong-pass
```

Use the returned token on all private endpoints:

```bash
curl http://localhost:8080/videos \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## API endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/auth/register` | Public | Register a user; role defaults to `CUSTOMER` |
| `POST` | `/auth/login` | Public + Basic credentials | Authenticate and receive a JWT |
| `GET` | `/videos?availableOnly=true` | CUSTOMER, ADMIN | List available videos (set false for the full live catalog) |
| `GET` | `/videos/{id}` | CUSTOMER, ADMIN | Get one video |
| `POST` | `/videos` | ADMIN | Create an available video |
| `PUT` | `/videos/{id}` | ADMIN | Replace editable video details |
| `DELETE` | `/videos/{id}` | ADMIN | Soft-delete a video; active rentals are rejected |
| `POST` | `/videos/{id}/rent` | CUSTOMER, ADMIN | Rent a video |
| `POST` | `/videos/{id}/return` | CUSTOMER, ADMIN | Return the caller's video |
| `POST` | `/books/{id}/return` | CUSTOMER, ADMIN | Compatibility alias for the assignment's `/books` typo |
| `GET` | `/rentals?activeOnly=false` | CUSTOMER, ADMIN | View the caller's rental history |

Video request body:

```json
{
  "title": "Arrival",
  "director": "Denis Villeneuve",
  "genre": "Science Fiction"
}
```

## Design decisions

- Both roles may browse, rent, and return videos. `ADMIN` adds catalog-management privileges but remains a valid renter.
- A rental is a separate historical record linking one user and one video. Returning sets `returned_at`; history is retained.
- `videos.available` is the current catalog state. Rent and return operations lock the user and video rows in one transaction, preventing concurrent double-rentals and requests that bypass the two-active-rental limit.
- Video deletion is soft deletion. This preserves foreign-key integrity and rental history. A currently rented video cannot be deleted.
- Email addresses are normalized to lowercase and uniquely constrained. Passwords are encoded with BCrypt and never returned by the API.
- Public registration accepts `ADMIN` because the assignment explicitly requires registration with a role. In a production system, admin creation should instead be a protected bootstrap or admin-only operation.

The schema is created and versioned by `src/main/resources/db/migration/V1__create_schema.sql`; Hibernate validates it at startup rather than mutating it.

## Error behavior

Errors use a consistent JSON body containing timestamp, status, error, message, path, and optional validation errors.

- `400 Bad Request`: malformed input or validation failure
- `401 Unauthorized`: missing/invalid authentication
- `403 Forbidden`: authenticated role lacks permission
- `404 Not Found`: requested entity does not exist
- `409 Conflict`: duplicate email, unavailable video, third active rental, invalid return, or deletion of a rented video

## Tests

```bash
./mvnw test
```

The suite contains service-level tests and an end-to-end MockMvc flow covering registration, Basic login, JWT use, role authorization, video creation, two-rental enforcement, return, and renting again. Tests use H2 in MySQL compatibility mode and do not require Docker.

## Postman

Import `postman/RentVideo.postman_collection.json`. Run **Register customer** and **Login customer** first; the login script stores the JWT in the collection's `token` variable. To manage videos, register/login an admin and replace that variable with the admin token.
