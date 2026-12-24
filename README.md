# User records API

A REST API that stores administrative records of people: identity, contact, housing, income, contracts and emergency contact. Built with Java 17, Spring Boot 3 and MySQL.

## Run it

Start a MySQL server, then the API. Choose your own password.

```bash
export DB_PASSWORD=choose-a-password
docker run -d --name records-db -e MYSQL_ROOT_PASSWORD="$DB_PASSWORD" -p 3306:3306 mysql:8.4
./mvnw spring-boot:run
```

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/user` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | none, required |

## API

| Method | Path | Result |
|---|---|---|
| GET | `/api/users` | All records |
| GET | `/api/users/{id}` | One record, or 404 |
| POST | `/api/users` | Creates a record |
| PUT | `/api/users/{id}` | Replaces a record, or 404 |
| DELETE | `/api/users/{id}` | Deletes a record, or 404 |

```bash
curl -X POST localhost:8089/api/users -H 'Content-Type: application/json' \
  -d '{"name": "Test", "contact": {"email": "test@example.com"}}'
```

## Test it

```bash
./mvnw test
```

The tests use an H2 database in memory, so they need no MySQL server.

## Limits

There is no login. Do not store real personal data.
