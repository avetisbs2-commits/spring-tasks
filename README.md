# Spring Tasks

This project contains separate Spring Boot practice modules.

Each module is an independent Maven module and can be started separately.

The modules will grow from simple to harder topics:

```text
REST API
Spring Data JPA / Hibernate
PostgreSQL
validation
service layer
exceptions
DTOs
relationships
background jobs
logging
JWT authentication
OAuth2 login
calling an external REST API
```

## Project Structure

```text
spring-tasks/
├── README.md
├── pom.xml
├── .gitignore
├── user-crud-rest/
│   ├── README.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
├── user-crud-mvc/
│   ├── README.md
│   ├── pom.xml
│   └── src/
├── product-validation-rest/
│   ├── README.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
├── job-basics/
│   ├── README.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
├── logging-basics/
│   ├── README.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
├── jwt-basics/
│   ├── README.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
├── oauth2-login-github/
│   ├── README.md
│   ├── TODO.md
│   ├── pom.xml
│   └── src/
├── weather-buddy/
│   ├── README.md
│   ├── TODO.md
│   ├── pom.xml
│   ├── requests.http
│   └── src/
└── map-buddy/
    ├── README.md
    ├── TODO.md
    ├── pom.xml
    ├── requests.http
    └── src/
```

## Current Modules

```text
user-crud-rest   - simple CRUD for User: REST API (JSON) + Hibernate + PostgreSQL   (port 8080)
user-crud-mvc    - simple CRUD for User: Spring MVC + Thymeleaf pages + Hibernate + PostgreSQL   (port 8081)
product-validation-rest - product API: DTOs, validation, filtering, layers, HTTP responses (port 8082)
job-basics      - one-time jobs, job status, and a recurring scheduler example (port 8083)
logging-basics  - SLF4J + Logback: log levels, parameterized messages, MDC correlation ids, masking, JSON logs (port 8084)
jwt-basics      - login, signed JWTs, bearer requests, and protected endpoints (port 8085)
oauth2-login-github - browser login with GitHub, callback, session, and profile page (port 8086)
weather-buddy   - call the public Open-Meteo API with RestClient: JSON DTOs, mapping, timeouts, provider errors (port 8087)
map-buddy       - address finder with a Leaflet map: Geoapify geocoding with an API key, your own provider DTOs, coordinate order, errors (port 8088)
```

The two user modules use the same `user_crud` database and `users` table. The product module uses a separate `product_catalog` database. The jobs, logging, JWT, GitHub login, weather, and map modules need no database. The weather and map modules need internet access when you run them, but not for their tests. The map module also needs free Geoapify API keys to run (see its README).

## What You Need

- JDK 21 or newer
- Maven (or the Maven in IntelliJ IDEA)
- PostgreSQL installed and running on your computer

## Start A Module From IntelliJ

1. Open the `spring_tasks` folder as a Maven project.
2. Open the main class of the module (for example `UserCrudApplication`).
3. Click the green `Run` button.

## Start A Module From The Terminal

```bash
cd job-basics      # or another module
mvn spring-boot:run
```

## Run The Tests

From `spring_tasks`:

```bash
mvn test
```

Tests for student tasks are intentionally red until their TODOs are completed.

## Notes

- Each module has its own `README.md` with a step-by-step guide.
- The modules are separate and do not share code.
