# Cinema Room

A REST service for a virtual movie theater, built with Spring Boot and Kotlin.
It shows available seats, sells and refunds tickets, and reports venue statistics to managers.

The room has 9 rows × 9 seats. Rows 1–4 cost **10**, rows 5–9 cost **8**.
All state is kept in memory, so it resets when the app restarts.

## Requirements

- JDK 23 (pinned in `.tool-versions`)
- Gradle 9.6.1 — no install needed; the bundled wrapper `./gradlew` downloads it

## Run

```bash
./gradlew bootRun      # starts on http://localhost:8080
./gradlew test         # runs the test suite
```

## API

All JSON fields use `snake_case`. Errors return `{ "error": "<message>" }`.

| Method | Path                  | Purpose                            |
|--------|-----------------------|------------------------------------|
| `GET`  | `/seats`              | List room size and available seats |
| `POST` | `/purchase`           | Buy a ticket for a seat            |
| `POST` | `/return`             | Refund a ticket by token           |
| `GET`  | `/stats?password=...` | Manager statistics                 |

### `GET /seats`

```bash
curl localhost:8080/seats
```

```json
{
  "total_rows": 9,
  "total_columns": 9,
  "available_seats": [
    {
      "row": 1,
      "column": 1,
      "price": 10
    },
    ...
    {
      "row": 9,
      "column": 9,
      "price": 8
    }
  ]
}
```

### `POST /purchase`

```bash
curl -X POST localhost:8080/purchase \
  -H 'Content-Type: application/json' \
  -d '{"row": 3, "column": 4}'
```

```json
{
  "token": "e739269a-7031-4eed-a49c-65d8ac11f556",
  "ticket": {
    "row": 3,
    "column": 4,
    "price": 10
  }
}
```

| Status | Error                                               |
|--------|-----------------------------------------------------|
| 400    | `The ticket has been already purchased!`            |
| 400    | `The number of a row or a column is out of bounds!` |

### `POST /return`

```bash
curl -X POST localhost:8080/return \
  -H 'Content-Type: application/json' \
  -d '{"token": "e739269a-7031-4eed-a49c-65d8ac11f556"}'
```

```json
{
  "returned_ticket": {
    "row": 3,
    "column": 4,
    "price": 10
  }
}
```

The seat becomes available again and the token stops working.

| Status | Error          |
|--------|----------------|
| 400    | `Wrong token!` |

### `GET /stats`

```bash
curl 'localhost:8080/stats?password=super_secret'
```

```json
{
  "current_income": 28,
  "number_of_available_seats": 78,
  "number_of_purchased_tickets": 3
}
```

Returned tickets are not counted.

| Status | Error                                                        |
|--------|--------------------------------------------------------------|
| 401    | `The password is wrong!` (missing, empty, or wrong password) |

## Configuration

`src/main/resources/application.properties`:

| Property                | Default        | Meaning                                  |
|-------------------------|----------------|------------------------------------------|
| `cinema.rows`           | `9`            | Number of rows                           |
| `cinema.columns`        | `9`            | Seats per row                            |
| `cinema.stats-password` | `super_secret` | Password for `/stats`; must not be blank |

Any property can be overridden with an environment variable, e.g.
`CINEMA_STATS_PASSWORD=changeme ./gradlew bootRun`.

## Project structure

```
src/main/kotlin/com/example/cinema_room/
├── config/       CinemaProperties — room size and stats password
├── controller/   REST endpoints + GlobalExceptionHandler
├── dto/          Request and response JSON shapes
├── exception/    Domain errors with their exact messages
├── model/        Seat
└── service/      CinemaService — seats, purchases, refunds, stats
```

Each endpoint has a MockMvc test in `src/test/kotlin/.../controller/`.
