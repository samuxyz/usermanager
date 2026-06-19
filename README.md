# User Manager

A REST API built with Spring Boot for managing users and their documents.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Security + JWT
- PostgreSQL
- Liquibase
- Lombok
- Logstash
- Actuator

### Test suites, packages & plugins

- Spring Security Test
- Junit Jupiter
- Jacoco
- Testcontainers

## Prerequisites

- Java 17
- Maven
- PostgreSQL or MySQL (running locally for development)

## Local Setup

### 1. Create the database
```bash
createdb usermanager
```

### 2. Configure environment

Create `src/main/resources/application-local.properties`:
```properties
DB_URL=jdbc:postgresql://localhost:5432/usermanager
DB_USERNAME=postgres
DB_PASSWORD=yourpassword
jwt.secret=your-super-secret-key-that-is-at-least-32-characters-long
jwt.expiration=86400000
```

### 3. Run the app
```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`

## API Documentation

Once running, visit:

http://localhost:8080/swagger-ui/index.html

## Actuator

Spring Boot Actuator exposes monitoring and management endpoints.

### Usage

Check app health:
```bash
curl http://localhost:8080/actuator/health
```

Other endpoints require admin authentication