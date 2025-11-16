# API Gateway Service

## Overview

The API Gateway is the single entry point for all client requests in our microservices architecture. It handles routing, load balancing, rate limiting, and authentication.

## Key Features

✅ **Request Routing** - Routes requests to appropriate microservices  
✅ **Load Balancing** - Distributes load across multiple service instances  
✅ **Rate Limiting** - Prevents abuse with Redis-based rate limiting  
✅ **Circuit Breaking** - Protects against cascading failures  
✅ **JWT Validation** - Validates authentication tokens  
✅ **Request/Response Logging** - Monitors all traffic  
✅ **CORS Handling** - Manages cross-origin requests  

## Port

**8080**

## Dependencies

- Spring Cloud Gateway
- Netflix Eureka Client (Service Discovery)
- Resilience4j (Circuit Breaker)
- Redis (Rate Limiting)
- JWT (Authentication)

## Configuration

### Routes

| Path | Target Service | Features |
|------|---------------|----------|
| `/api/auth/**` | Auth Service | Rate limiting |
| `/api/transactions/**` | Transaction Service | Circuit breaker |
| `/api/accounts/**` | Account Service | Circuit breaker |
| `/api/notifications/**` | Notification Service | - |
| `/api/saga/**` | SAGA Orchestrator | - |

### Rate Limiting

- **Strategy**: Per user (from JWT) or per IP address
- **Limit**: 10 requests per second
- **Burst Capacity**: 20 requests
- **Backend**: Redis

### Circuit Breaker

- **Sliding Window**: 10 calls
- **Failure Threshold**: 50%
- **Wait Duration**: 10 seconds
- **Half-Open Calls**: 3

## Running the Service

### Prerequisites

- Java 17+
- Maven 3.8+
- Redis (running on localhost:6379)
- Eureka Server (running on localhost:8761)

### Start the Service

```bash
cd backend/api-gateway
mvn clean install
mvn spring-boot:run
```

### Verify Health

```bash
curl http://localhost:8080/actuator/health
```

## How It Works

### 1. Request Flow

```
Client → API Gateway → [JWT Validation] → [Rate Limiting] → [Circuit Breaker] → Microservice
```

### 2. JWT Validation

- Extracts JWT from `Authorization: Bearer <token>` header
- Validates token signature and expiration
- Adds user information to headers for downstream services:
  - `X-User-Id`: User's unique identifier
  - `X-User-Email`: User's email
  - `X-User-Role`: User's role (ADMIN, MANAGER, USER)

### 3. Rate Limiting

Uses Redis to track request counts:
- Key: User ID (from JWT) or IP address
- Window: 1 second
- Limit: 10 requests
- Returns `429 Too Many Requests` when limit exceeded

### 4. Circuit Breaker

Monitors service health:
- **CLOSED**: Normal operation, all requests pass through
- **OPEN**: Service is failing, requests fail immediately with fallback
- **HALF_OPEN**: Testing if service recovered

### 5. Fallback Responses

When circuit breaker is open, returns friendly error messages:

```json
{
  "timestamp": "2024-11-12T10:30:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Transaction Service is temporarily unavailable. Please try again later.",
  "path": "Unknown"
}
```

## Testing

### 1. Test Routing

```bash
# Login (no authentication required)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@fintech.demo","password":"Demo123!"}'

# Get transactions (requires JWT)
curl http://localhost:8080/api/transactions \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```

### 2. Test Rate Limiting

```bash
# Send 25 requests rapidly (should get 429 after 20 requests)
for i in {1..25}; do
  curl http://localhost:8080/api/auth/validate
  echo "Request $i"
done
```

### 3. Test Circuit Breaker

```bash
# Stop transaction service, then:
curl http://localhost:8080/api/transactions
# Should get fallback response
```

## Monitoring

### Health Endpoint

```bash
curl http://localhost:8080/actuator/health
```

Response:
```json
{
  "status": "UP",
  "components": {
    "circuitBreakers": {
      "status": "UP"
    },
    "gateway": {
      "status": "UP"
    },
    "redis": {
      "status": "UP"
    }
  }
}
```

### Gateway Routes

```bash
curl http://localhost:8080/actuator/gateway/routes
```

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

## Configuration Files

### application.yml

Main configuration file with:
- Server port
- Route definitions
- Rate limiting settings
- Circuit breaker settings
- JWT configuration
- Eureka settings

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | Secret key for JWT validation | Base64 encoded demo key |
| `SPRING_REDIS_HOST` | Redis host | localhost |
| `SPRING_REDIS_PORT` | Redis port | 6379 |
| `EUREKA_URI` | Eureka server URL | http://localhost:8761/eureka/ |

## Security Considerations

### ✅ Implemented

- JWT token validation
- Rate limiting to prevent abuse
- CORS configuration
- Request/response logging
- Circuit breakers to prevent cascading failures

### ⚠️ For Production

- Use proper secret management (AWS Secrets Manager, HashiCorp Vault)
- Enable HTTPS/TLS
- Add request/response size limits
- Implement API key validation for service-to-service calls
- Add more sophisticated rate limiting (per endpoint, per user tier)
- Implement request signing
- Add DDoS protection

## Troubleshooting

### Issue: 401 Unauthorized

**Cause**: Invalid or expired JWT token

**Solution**: 
1. Check if token is present in Authorization header
2. Verify token format: `Bearer <token>`
3. Check token expiration
4. Ensure JWT secret matches auth service

### Issue: 429 Too Many Requests

**Cause**: Rate limit exceeded

**Solution**:
1. Wait for rate limit window to reset (1 second)
2. Reduce request frequency
3. Implement exponential backoff in client

### Issue: 503 Service Unavailable

**Cause**: Circuit breaker is open

**Solution**:
1. Check if downstream service is running
2. Check service health endpoints
3. Wait for circuit breaker to transition to half-open
4. Check circuit breaker metrics

### Issue: Routes not working

**Cause**: Service discovery or routing misconfiguration

**Solution**:
1. Verify Eureka server is running
2. Check if services are registered with Eureka
3. Review route configurations in application.yml
4. Check gateway logs for routing errors

## Logs

View logs:
```bash
tail -f logs/api-gateway.log
```

Key log patterns:
- `>>> Request:` - Incoming request
- `<<< Response:` - Outgoing response
- `CircuitBreaker` - Circuit breaker state changes
- `RateLimiter` - Rate limiting events

## For New Developers

### Understanding API Gateway

Think of the API Gateway as a **smart receptionist**:
1. **Receives** all requests from clients
2. **Checks** if the requester is authenticated (JWT)
3. **Limits** how many requests they can make (rate limiting)
4. **Protects** against failing services (circuit breaker)
5. **Routes** the request to the correct service
6. **Logs** everything for monitoring

### Key Classes

1. **ApiGatewayApplication.java**: Main entry point
2. **JwtAuthenticationFilter.java**: Validates JWT tokens
3. **RequestLoggingFilter.java**: Logs all requests
4. **FallbackController.java**: Handles service failures
5. **JwtUtil.java**: JWT parsing and validation
6. **GatewayConfig.java**: Rate limiting configuration

### Code Flow

```
1. Request arrives at API Gateway
2. RequestLoggingFilter logs the request
3. JwtAuthenticationFilter validates JWT (if required)
4. Rate limiter checks request count
5. Circuit breaker checks service health
6. Request is routed to microservice
7. Response is returned to client
8. RequestLoggingFilter logs the response
```

## Related Documentation

- [Spring Cloud Gateway Docs](https://spring.io/projects/spring-cloud-gateway)
- [Resilience4j Docs](https://resilience4j.readme.io/)
- [JWT Introduction](https://jwt.io/introduction)
