# SmartNotify

SmartNotify is a complete, production-grade Notification Delivery System with an API Gateway.

## Architecture

```
Client
  │
  ▼
[ API Gateway (Port 8080) ] ──(Rate Limiting & JWT Auth)
  │
  ▼
[ Notification Service (Port 8081) ] ──(REST API)
  │
  ▼
[ Kafka Topic: notification-requests ]
  │
  ▼
[ Notification Consumer ] ──(Template Rendering)
  │
  ▼
[ Fallback Chain Engine ]
  ├──► [ Push Adapter ] ──(Success/Fail)
  ├──► [ SMS Adapter ]  ──(Success/Fail)
  └──► [ Email Adapter] ──(Success/Fail)
  │
  ▼
[ Oracle DB & Redis ]
```

## Tech Stack
| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17 | Core programming language |
| Spring Boot | 3.2.4 | Framework |
| Spring Cloud Gateway | 2023.0.1 | API Gateway & rate limiting |
| Spring WebFlux & Security | 3.2 | Reactive Auth & JWT validation |
| Spring Data JPA | 3.2 | DB Operations |
| Oracle XE | 21.3.0-xe | Relational database |
| Redis | 7 | Distributed rate limiting |
| Kafka | 7.5.0 | Async message queuing |

## Prerequisites
- Java 17+
- Docker Desktop (minimum 4GB RAM allocated — Oracle XE requires it)
- Docker Compose

## Quick Start
1. Unzip the project.
2. `cd smartnotify`
3. `docker-compose up --build`
   
**NOTE**: First startup takes 3-5 minutes because the Oracle DB needs time to initialize. Wait until you see "DATABASE IS READY TO USE" in the logs before interacting with the system.

## API Usage

1. **Get JWT token**
```bash
curl -X POST http://localhost:8080/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username": "user1", "password": "pass123"}'
```

2. **Send notification**
```bash
curl -X POST http://localhost:8080/api/notifications/send \
     -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
     -H "Content-Type: application/json" \
     -d '{
           "userId": "user-123",
           "type": "ORDER_SHIPPED",
           "channels": ["PUSH", "SMS", "EMAIL"],
           "templateData": {
             "name": "Alice",
             "orderId": "ORD-9981",
             "deliveryDate": "June 20",
             "trackingUrl": "https://track.example.com/ORD-9981"
           }
         }'
```

3. **Check status**
```bash
curl -X GET http://localhost:8080/api/notifications/<NOTIFICATION_ID>/status \
     -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```

4. **View stats**
```bash
curl -X GET http://localhost:8080/api/notifications/stats \
     -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```

## Fallback Chain
The fallback chain processes the requested channels in order. For instance, if channels are `["PUSH", "SMS", "EMAIL"]`, the engine will try PUSH first. If it fails, it retries up to 3 times with exponential backoff. If it still fails, it moves to SMS, and so on. A successful channel ends the chain. 

## Rate Limiting
- **Gateway-level**: Limits to 20 requests per minute per IP using Redis.
- **User-level**: Custom Redis-based rate limiter in Notification Service, capping each user to 10 notifications per hour.

## Dead-Letter Queue
If all channels fail to deliver a notification, the message is sent to the `notification-dlq` Kafka topic. You can inspect this topic to manually retry or analyze persistent failures.

## Swagger UI
Available at: http://localhost:8081/swagger-ui.html

## Key Design Decisions
- **Oracle DB**: Enterprise standard, robust JSON and ACID compliance.
- **Kafka**: Essential for decoupled, high-throughput asynchronous processing.
- **Two-Level Rate Limiting**: Gateway protects against DDoS; service-level protects business logic.
- **Simulated Adapters**: Avoids the need for real provider API keys, perfect for a runnable local demo.

## Troubleshooting
- **Oracle takes too long**: Increase Docker memory to 4GB+.
- **Notification Service starts before Oracle is ready**: Run `docker-compose restart notification-service`.
- **Connect to Oracle directly**: `docker exec -it oracle-free sqlplus SYSTEM/Oracle123@FREEPDB1`
