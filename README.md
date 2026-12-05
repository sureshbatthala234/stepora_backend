# stepora_backend

Spring Boot + MySQL backend for the **Stepora Footwear** e-commerce platform.

## Tech Stack
- Java 17+ / Spring Boot
- Spring Security + JWT Authentication & Role-Based Authorization (`ADMIN`, `CUSTOMER`)
- Spring Data JPA / Hibernate
- MySQL (`database/shoe_store_schema.sql`)
- Razorpay Payment Integration
- Ollama AI Chat Integration

## Environment Variables
Configure the following before running:
- `DB_URL` (default: `jdbc:mysql://localhost:3306/shoe_store?...`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD`
- `JWT_SECRET`
- `ADMIN_SECRET_CODE`
- `RAZORPAY_KEY_ID`
- `RAZORPAY_KEY_SECRET`

## Run Locally
```bash
mvn spring-boot:run
```
