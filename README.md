# URL Shortener API - Setup & Run Guide

Follow the instructions below to configure, compile, test, and run the URL Shortener application locally.

---

## 1. Prerequisites

Make sure you have the following installed on your machine:
- **Java 21 JDK** (or higher)
- **Maven** (or use the provided `./mvnw` wrapper)
- **Docker & Docker Compose** (highly recommended for automatic setup)

---

## 2. Option A: Run via Docker Compose (Recommended)

This options boots both the application and the PostgreSQL database inside isolated containers, configuring connections and credentials automatically.

1. **Start the services**:
   Navigate to the project root and run:
   ```bash
   docker-compose up --build
   ```
2. **Access the application**:
   Once the logs indicate the server has started, the API will be available at `http://localhost:8080`.
3. **Stop the services**:
   To tear down the containers and release resources, run:
   ```bash
   docker-compose down
   ```

---

## 3. Option B: Run on Host Machine (Manual Setup)

Use this option if you want to run the application directly on your host environment.

1. **Create PostgreSQL Database**:
   Log in to your local PostgreSQL instance and create a database:
   ```sql
   CREATE DATABASE url_shortener;
   ```
2. **Configure Environment Variables**:
   Set database connection credentials in your terminal session:
   ```bash
   export DB_HOST=localhost
   export DB_PORT=5432
   export DB_NAME=url_shortener
   export DB_USER=your_postgres_username
   export DB_PASSWORD=your_postgres_password
   ```
3. **Start the Application**:
   Compile and run the Spring Boot server using the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   The application will be accessible at `http://localhost:8080`.

---

## 4. Run Automated Tests

To execute the unit and integration tests (which run inside an isolated in-memory H2 database context and do not require your PostgreSQL database to be online):
```bash
./mvnw clean test
```

---

## 5. API Documentation

Once the server is running on port 8080:
- **Interactive Swagger UI Console**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) (Use this to test live endpoints directly from your browser)
- **Raw OpenAPI JSON Spec**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
