# SmartEvent - Dynamic Pricing Engine

A production-ready event booking system with dynamic pricing algorithm built with Spring Boot 3, Java 21, and JWT authentication.

---

## Tech Stack

- Java 21
- Spring Boot 3.3.4
- Spring Security 6
- JWT (jjwt 0.12.6)
- Spring Data JPA
- MySQL 8.0
- Lombok
- Swagger / OpenAPI 3
- Docker
- Maven

---

## Key Features

| Feature | Description |
|---------|-------------|
| JWT Authentication | Role-based access with ORGANIZER and CUSTOMER roles |
| Dynamic Pricing | Price updates automatically every 5 minutes |
| Optimistic Locking | Handles concurrent bookings without conflicts |
| Price History | Tracks all price changes with reasons |
| API Documentation | Swagger UI for easy testing |
| Docker Support | One-command deployment |

---

## Pricing Algorithm

The price is recalculated every 5 minutes using three weighted factors:

- Booking Ratio (50%) - How many tickets are sold
- View Score (30%) - How many people viewed the event
- Urgency Score (20%) - Time remaining until the event

Maximum price increase is 50% above base price.

---

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login & get JWT token |

### Events

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/events | Create event (ORGANIZER) |
| GET | /api/events | Get all events |
| GET | /api/events/{id} | Get event by ID |

### Bookings

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/bookings | Book tickets (CUSTOMER) |
| GET | /api/bookings/my-bookings | Get my bookings |

---

## Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/ArpanC6/smartevent-pricing-engine.git

# 2. Create database
CREATE DATABASE smartevent_db;

# 3. Update application.properties with your credentials

# 4. Run the application
mvn spring-boot:run

# 5. Open Swagger UI
http://localhost:8080/swagger-ui.html
```

---

## Docker Deployment

```bash
# Build the JAR
mvn clean package

# Run with Docker Compose
docker-compose up -d

# Stop containers
docker-compose down
```

---

## Database Schema

| Table | Columns |
|-------|---------|
| users | id, name, email, password, role |
| events | id, title, venue, base_price, current_price, total_capacity, available_seats, event_date_time, status, view_count, version |
| bookings | id, customer_id, event_id, number_of_tickets, total_amount, status |
| price_history | id, event_id, old_price, new_price, reason, changed_at |

---

## Author

**Arpan Chakraborty**

- GitHub: [ArpanC6](https://github.com/ArpanC6)
- Repository: [smartevent-pricing-engine](https://github.com/ArpanC6/smartevent-pricing-engine)

---

## License

MIT License - feel free to use and modify.