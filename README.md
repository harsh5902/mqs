# Message Queue Service (Spring Boot + PostgreSQL + Kafka)

A simple message queue API built with Spring Boot.
- REST endpoints for enqueue/dequeue/list messages
- PostgreSQL for persistence
- Kafka for message transport
- Basic Auth security enabled

## 1) Prerequisites

Install and run:
- Java 17+
- Docker Desktop
- PostgreSQL (running on `localhost:5432`)

Optional checks:
```powershell
java -version
docker --version
docker compose version
```

## 2) Clone / Open Project

Open this folder in VS Code:
```text
c:\Users\asus\Projects\MessageQueue\mqs
```

## 3) Database Setup (PostgreSQL)

Create database:
- Name: `messagequeue`

Current DB config is in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/messagequeue
spring.datasource.username=postgres
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
```

If your local username/password is different, update those values.

## 4) Start Kafka (Docker)

From project root:
```powershell
docker compose up -d
```

Check status:
```powershell
docker compose ps
```

Expected service/container: `mqs-kafka`

## 5) Run the Spring Boot App

From project root:
```powershell
.\mvnw.cmd spring-boot:run
```

> Important: Use `.\mvnw.cmd` (not `.[mvnw.cmd]`).

App default URL:
- `http://localhost:8080`

## 6) Authentication

Basic Auth is enabled.
- Username: `admin`
- Password: `admin123`

Defined in:
- `src/main/java/com/MessageQueue/mqs/config/SecurityConfig.java`

## 7) API Endpoints

Base path:
- `/api/messages`

### Enqueue message
```http
POST /api/messages/{queueName}/send
```
Example:
```powershell
curl.exe -u admin:admin123 -H "Content-Type: application/json" -d "{\"id\":\"101\",\"content\":\"hello kafka\",\"sender\":\"asus\"}" http://localhost:8080/api/messages/main/send
```

### Dequeue message
```http
GET /api/messages/{queueName}/receive
```
Example:
```powershell
curl.exe -u admin:admin123 http://localhost:8080/api/messages/main/receive
```

### Check queue empty
```http
GET /api/messages/{queueName}/isEmpty
```
Example:
```powershell
curl.exe -u admin:admin123 http://localhost:8080/api/messages/main/isEmpty
```

### List messages (paged)
```http
GET /api/messages/{queueName}/all?page=0&size=5
```
Example:
```powershell
curl.exe -u admin:admin123 "http://localhost:8080/api/messages/main/all?page=0&size=5"
```

## 8) Typical Run Flow

1. Start PostgreSQL
2. Start Kafka: `docker compose up -d`
3. Start app: `.\mvnw.cmd spring-boot:run`
4. Send/receive messages with the API commands above

## 9) Stop Everything

Stop Spring Boot app:
- Press `Ctrl + C` in its terminal

Stop Kafka:
```powershell
docker compose down
```

## 10) Troubleshooting

### `mvnw` command fails on Windows
Use exactly:
```powershell
.\mvnw.cmd spring-boot:run
```

### Kafka image/tag pull errors
Use the included `docker-compose.yml` (already updated to a valid image).
Then run:
```powershell
docker compose pull kafka
docker compose up -d kafka
```

### App asks for username/password
This is expected (Basic Auth enabled). Use:
- `admin` / `admin123`

### DB connection errors
Verify:
- PostgreSQL service is running
- Database `messagequeue` exists
- Credentials in `application.properties` are correct

## 11) Run Tests

```powershell
.\mvnw.cmd test
```

---
If you want, add a `.env`-based setup next so DB/Kafka/security credentials are configurable without editing source files.
