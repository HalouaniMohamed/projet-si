# User records API

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A REST API that stores administrative records of people: identity, contact, housing, income, contracts and emergency contact. Built with Java 17, Spring Boot 4 and MySQL. It shows how to keep the API separate from the database tables, and how to test it on a real database.

```mermaid
flowchart LR
  client[Client] -->|HTTP + login| control
  subgraph api[Spring Boot API]
    control[control: HTTP and errors] --> service[service: transaction and mapping]
    service --> repository[repository: queries]
  end
  repository --> db[(MySQL)]
  flyway[Flyway: SQL migrations] -->|creates the tables at startup| db
```

## Run it

You need Java 17 and Docker. Choose your own two passwords, and do not put them in Git.

```bash
export DB_PASSWORD=choose-a-password
export API_PASSWORD=choose-another-password
docker run -d --name records-db -p 3306:3306 \
  -e MYSQL_DATABASE=records -e MYSQL_USER=records -e MYSQL_PASSWORD="$DB_PASSWORD" \
  -e MYSQL_RANDOM_ROOT_PASSWORD=yes mysql:8.4
./mvnw spring-boot:run
```

MySQL needs some seconds for its first start. If the API stops with a connection error, start it again.

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/records` |
| `DB_USER` | `records` |
| `DB_PASSWORD` | none, required |
| `API_USER` | `admin` |
| `API_PASSWORD` | none, required |

## API

All paths need the login (HTTP Basic), except the health check.

| Method | Path | Result |
|---|---|---|
| GET | `/api/users?page=0&size=20` | One page of the list: id and names only |
| GET | `/api/users/{id}` | One full record, or 404 |
| POST | `/api/users` | Creates a record: 201 and its address in `Location` |
| PUT | `/api/users/{id}` | Replaces a record, or 404. A section that you leave out is deleted |
| DELETE | `/api/users/{id}` | Deletes a record and all its sections, or 404 |
| GET | `/actuator/health` | `UP`, or 503 when the database does not answer |

```bash
curl -u "admin:$API_PASSWORD" localhost:8089/api/users -H 'Content-Type: application/json' \
  -d '{"name": "Test", "birthDate": "1990-05-17", "contact": {"email": "test@example.com"}}'
```

Wrong input gives a 400 answer that names each wrong field:

```json
{"title": "Bad Request", "status": 400, "errors": {"contact.email": "must be a well-formed email address"}}
```

## Test it

```bash
./mvnw verify
```

Docker must be running: the tests start a real MySQL server in a container and remove it at the end.

## How it works

```
control      HTTP: paths, status codes, errors
dto          What the API receives and returns, with the input rules
service      The work, in one transaction, and the copy between dto and entities
entities     The database tables, as Java classes
repository   The database queries
db/migration The SQL that creates the tables (Flyway)
```

- The API never exposes the entities. A client cannot send a database id, so it cannot overwrite another record.
- Flyway creates the tables, and Hibernate only checks them. To change a table, add a file `V2__...sql`. Never edit `V1`.
- Money is `BigDecimal`, because `double` cannot store 0.10 exactly.

## Limits

- There is one shared account, no roles, and no HTTPS. The IBAN and the health data are not encrypted in the database. Do not store real personal data.
- If two people change the same record at the same time, the last one wins.

## Credits

Reworked in December 2026 with the help of Claude. The commits show it.
