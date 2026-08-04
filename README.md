# SaFar — Hotel Booking & AI Review Summarization Platform

A full-stack hotel booking and review management system built with **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Redis**, and **Spring AI**. 

It features JWT-based authentication, role-based access control (User, Owner, Admin), dynamic search filtering, and LLM-powered hotel review summarization with Redis response caching.

---

## Key Features

- **JWT Authentication & RBAC**: Secure endpoints with JSON Web Tokens and role-based permissions (`ROLE_USER`, `ROLE_OWNER`, `ROLE_ADMIN`).
- **Hotel Discovery & Filtering**: Search hotels by city, country, price range, required guest capacity, minimum rating, specific amenities, and date availability.
- **Booking Management**: Complete lifecycle support for creating, viewing, updating, and cancelling hotel reservations with strict ownership checks.
- **AI Review Summarization**: Integrates **Spring AI** and local **Ollama** (`llama3.1`) using structured JSON output conversion (`BeanOutputConverter`) to generate instant summaries of hotel guest feedback.
- **Redis Caching Layer**: Caches AI-generated review summaries for 24 hours to reduce LLM latency and prompt repetition.
- **Interactive API Docs & Seed Data**: Pre-seeded demo dataset with automatically generated OpenAPI / Swagger UI specs.

---

## Tech Stack

| Domain | Technologies |
|---|---|
| **Language & Framework** | Java 21, Spring Boot 3.5 |
| **Security** | Spring Security, JJWT (io.jsonwebtoken) |
| **Data & Persistence** | Spring Data JPA, Hibernate, PostgreSQL 17 |
| **Caching** | Spring Data Redis |
| **AI Integration** | Spring AI, Ollama (`llama3.1`) |
| **API Documentation** | SpringDoc OpenAPI / Swagger UI |
| **Build & Containerization** | Maven, Docker, Docker Compose |

---

## Architecture Overview

```text
               +----------------------------------+
               |        Web Client / UI           |
               +----------------------------------+
                                |
                                v (HTTP / REST)
               +----------------------------------+
               |     Spring Boot Application      |
               | (Spring Security + Spring AI)    |
               +----------------------------------+
                 /              |               \
                /               |                \
               v                v                 v
   +------------------+  +--------------+  +---------------+
   |    PostgreSQL    |  |    Redis     |  | Ollama (LLM)  |
   | (Relational DB)  |  |   (Cache)    |  |  (Spring AI)  |
   +------------------+  +--------------+  +---------------+
```

---

## API Reference Overview

### 🔐 Authentication (`/auth`)
- `POST /auth/register` — Register a new user account
- `POST /auth/login` — Authenticate and receive a JWT bearer token

### 🏨 Hotels (`/hotels`)
- `GET /hotels` — List all hotels
- `GET /hotels/search` — Filter hotels by location, date range, price, guests, and amenities
- `GET /hotels/{id}` — Get detailed hotel information
- `POST /hotels` — Create a new hotel *(ADMIN only)*
- `PUT /hotels/{id}` — Update hotel details *(ADMIN / OWNER)*
- `DELETE /hotels/{id}` — Delete a hotel *(ADMIN only)*

### 📅 Bookings (`/bookings`)
- `POST /bookings` — Create a hotel reservation *(USER)*
- `GET /bookings/me` — Retrieve logged-in user's bookings *(USER)*
- `GET /bookings/owner` — View bookings for owned properties *(OWNER)*
- `GET /bookings` — View all system bookings *(ADMIN)*
- `DELETE /bookings/{id}` — Cancel a booking *(USER)*

### ⭐ Reviews & AI Summaries (`/reviews`)
- `POST /reviews` — Submit a hotel review
- `GET /reviews` — List all reviews
- `GET /reviews/{id}/summary` — Get AI-generated summary of hotel reviews (Redis-cached)

### 👤 User Management (`/users`)
- `GET /users` — List all users *(ADMIN)*
- `PATCH /users/{id}/promote-owner` — Promote user to OWNER role *(ADMIN)*

---

## Getting Started

### Prerequisites
- **Java 21** or later
- **Maven 3.8+** (or use included `./mvnw`)
- **Docker & Docker Compose**
- *(Optional for AI summaries)* **Ollama** installed with `llama3.1` model (`ollama pull llama3.1`)

---

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/hotel-booking.git
   cd hotel-booking
   ```

2. **Start Infrastructure Services (PostgreSQL & Redis)**
   ```bash
   docker compose up -d
   ```

3. **Start Ollama (Optional for AI Review Summaries)**
   If Ollama is installed locally:
   ```bash
   ollama run llama3.1
   ```

4. **Run the Spring Boot Application**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Access the Application**
   - **Web UI**: [http://localhost:8080](http://localhost:8080)
   - **Swagger OpenAPI Docs**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## Running Tests

Run the unit and integration test suite:

```bash
./mvnw test
```

---

## Configuration

Default properties are set in `src/main/resources/application.properties`:

| Property | Default Value | Description |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/hotel_booking` | PostgreSQL connection URL |
| `spring.data.redis.host` | `localhost` | Redis server host |
| `spring.ai.ollama.base-url` | `http://localhost:11434` | Ollama API endpoint |
| `spring.ai.ollama.chat.options.model` | `llama3.1` | LLM model name |
| `app.seed.enabled` | `true` | Seeds initial development data |

---

## License

This project is open-source under the [MIT License](LICENSE).
