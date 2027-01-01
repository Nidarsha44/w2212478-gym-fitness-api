# Gym & Fitness API

A Spring Boot REST API for a gym: members, trainers, fitness classes and class bookings.

| | |
|---|---|
| Module | 5COSC019W Object Oriented Programming |
| Student ID | W2212478 |
| Domain (last digit 8) | 8 – Gym & Fitness |
| Variant (second-to-last digit 7) | C – no-show penalty |
| Personal extension (F9) | Class recommendations for a member |

## Running it

You need Java 17 or later. Check that `java -version` and `JAVA_HOME` do not point at an older version.

```bash
./mvnw spring-boot:run
```

Then open Swagger UI at <http://localhost:8080/swagger-ui.html>. Example data is loaded at start-up.
Data is kept in memory, so it is reset each time the application restarts.

```bash
./mvnw test
```

## Endpoints

| Method and path | What it does |
|---|---|
| `GET /members`, `GET /members?name=amara`, `GET /members/{id}` | List members, search by name, get one |
| `POST /members`, `PUT /members/{id}`, `DELETE /members/{id}` | Create, update, delete |
| `GET /members/{id}/bookings` | One member's bookings (F5) |
| `GET /members/{id}/recommendations` | Recommended classes (F9) |
| `GET /trainers`, `GET /trainers/{id}` | List trainers, get one |
| `POST /trainers`, `PUT /trainers/{id}`, `DELETE /trainers/{id}` | Create, update, delete |
| `GET /trainers/{id}/classes` | One trainer's classes |
| `GET /classes`, `GET /classes?type=YOGA`, `GET /classes/{id}` | List, search by type (F8), get one |
| `POST /classes`, `PUT /classes/{id}`, `DELETE /classes/{id}` | Create, update, delete |
| `GET /classes/{id}/bookings` | One class's bookings |
| `POST /bookings` | Book a place in a class (F6, F7) |
| `GET /bookings`, `GET /bookings/{id}` | List bookings, get one |
| `PATCH /bookings/{id}/status` | Set to `CANCELLED`, `ATTENDED` or `NO_SHOW` |
| `GET /bookings/summary` | Revenue, penalties and counts (F8) |

Errors are returned as JSON, for example `{"status":404,"error":"Not Found","message":"Member 99 not found"}`.

## Booking rules

`POST /bookings` with `{"memberId": 1, "classId": 1}`:

1. The member and class must exist, otherwise 404.
2. The class must not have started, otherwise 400.
3. The member must not already have booked the class, otherwise 409.
4. The class must not be full, otherwise 409.
5. Total = price for the member's membership + no-show penalty.

An open booking can be cancelled until the class starts. After that it can only be marked attended or no-show.

### Values chosen

All of these are in `src/main/resources/application.properties`.

| Property | Value | Meaning |
|---|---|---|
| `booking.penalty-rule` | `no-show` | Active rule: `no-show` or `standard` (no penalty) |
| `booking.no-show.fee` | 5.00 | Pounds added to each new booking per recent no-show |
| `booking.no-show.maximum` | 15.00 | Most that can be added to one booking |
| `booking.no-show.window-days` | 30 | A no-show stops counting after this many days |
| `membership.basic.monthly-fee` | 20.00 | Basic members pay the full class price |
| `membership.premium.monthly-fee` | 45.00 | Premium members pay nothing per class |
| `membership.student.monthly-fee` | 15.00 | Students get a discount on class prices |
| `membership.student.discount-percent` | 20 | The size of that discount |
| `recommendation.maximum-results` | 3 | Classes recommended at once |

### Seeing the variant rule work

Member 1 has a recent no-show. Book them into class 1: the total is £15.00 (£10.00 + £5.00 penalty).
Change `booking.penalty-rule` to `standard`, restart, and repeat: the total is £10.00.

To create a new no-show, mark booking 4 as `NO_SHOW` (its class was yesterday), then book member 4 into any
upcoming class with space.

## Personal extension: class recommendations

`GET /members/{id}/recommendations` suggests upcoming classes that still have space and that the member has not
booked. Types the member has attended most come first, then the earliest classes. See `RecommendationService`,
`ClassRecommendation` and `RecommendationServiceTest`.

## Design

`controller` → `service` → `repository`, with `model`, `dto`, `rule`, `config` and `exception` packages.
Diagrams: [model classes](docs/class-diagram.png) and [layers](docs/layer-diagram.png).

See [DEVLOG.md](DEVLOG.md) for progress and [AI_USAGE.md](AI_USAGE.md) for the AI declaration.
