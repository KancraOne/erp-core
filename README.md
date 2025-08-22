# ERP Core Backend Services

A comprehensive Spring Boot backend application with PostgreSQL (read/write separation), RabbitMQ messaging, and Redis caching.

## Features

### Database Configuration
- **PostgreSQL** with read/write separation
- **HikariCP** connection pooling
- **JPA/Hibernate** with optimized settings
- Automatic routing based on repository annotations or method names

### Messaging System
- **RabbitMQ** with topic exchanges
- Publisher confirms and returns
- Dead letter queues for error handling
- Retry mechanisms with exponential backoff
- JSON message serialization

### Caching System
- **Redis** with connection pooling
- Spring Cache integration
- Multiple data structure support (String, Hash, List, Set)
- Custom cache service with utility methods
- Session management support

### Infrastructure
- **Docker Compose** setup for all services
- **Health checks** for all components
- **Environment-based configuration**
- **Comprehensive logging**

## Quick Start

### 1. Clone and Setup
```bash
git clone <repository-url>
cd erp-core
```

### 2. Start Infrastructure Services
```bash
docker-compose up -d
```

This will start:
- PostgreSQL Write DB (port 5432)
- PostgreSQL Read DB (port 5433) 
- RabbitMQ (port 5672, Management UI: 15672)
- Redis (port 6379)

### 3. Configure Environment
Copy `.env` file and adjust settings if needed:
```bash
cp .env .env.local
# Edit .env.local with your settings
```

### 4. Run Application
```bash
./mvnw spring-boot:run
```

## Service URLs

| Service | URL | Credentials |
|---------|-----|-------------|
| Application | http://localhost:8080 | - |
| RabbitMQ Management | http://localhost:15672 | admin/admin123 |
| Health Check | http://localhost:8080/actuator/health | - |

## API Testing Endpoints

### Database Testing
```bash
# Get all tables (READ database)
GET /api/test/tables

# Create test table (WRITE database)
POST /api/test/setup

# Insert test data (WRITE database)
POST /api/test/data
{
  "message": "Test message"
}

# Get test data (READ database)
GET /api/test/data

# Count test data (READ database)
GET /api/test/count
```

### RabbitMQ Testing
```bash
# Publish user event
POST /api/test/rabbitmq/user
{
  "event": "created",
  "userId": "user-123",
  "username": "testuser",
  "email": "test@example.com"
}

# Publish order event
POST /api/test/rabbitmq/order
{
  "event": "created",
  "orderId": "order-123",
  "customerId": "customer-456",
  "amount": 100.50,
  "status": "PENDING"
}

# Publish notification event
POST /api/test/rabbitmq/notification
{
  "event": "email",
  "notificationId": "notif-789",
  "recipient": "user@example.com",
  "subject": "Test Notification",
  "message": "This is a test notification"
}

# Publish delayed message
POST /api/test/rabbitmq/delayed
{
  "routingKey": "user.delayed",
  "delayMillis": 5000,
  "message": "This message will be delayed"
}

# Publish custom message
POST /api/test/rabbitmq/custom
{
  "routingKey": "custom.test",
  "payload": {
    "customData": "value"
  }
}
```

### Redis Testing
```bash
# Set a value
POST /api/test/redis/set
{
  "key": "test-key",
  "value": "test-value",
  "ttl": 3600
}

# Get a value
GET /api/test/redis/get/test-key

# Delete a value
DELETE /api/test/redis/delete/test-key

# Set hash value
POST /api/test/redis/hash/set
{
  "key": "user:123",
  "field": "name",
  "value": "John Doe"
}

# Get hash values
GET /api/test/redis/hash/user:123

# Push to list
POST /api/test/redis/list/push
{
  "key": "notifications",
  "value": "New notification",
  "direction": "left"
}

# Get list values
GET /api/test/redis/list/notifications?start=0&end=10

# Add to set
POST /api/test/redis/set/add
{
  "key": "user-roles",
  "member": "admin"
}

# Get set members
GET /api/test/redis/set/user-roles

# Get keys by pattern
GET /api/test/redis/keys?pattern=user:*

# Test Spring Cache annotations
GET /api/test/redis/cacheable-test/123  # First call - slow (2s delay)
GET /api/test/redis/cacheable-test/123  # Second call - fast (cached)

# Evict cache
DELETE /api/test/redis/cacheable-test/123
```

## Configuration

### Database Configuration
Environment variables for database settings:
```env
DB_WRITE_HOST=localhost
DB_WRITE_PORT=5432
DB_WRITE_NAME=erp_core_write
DB_WRITE_USERNAME=postgres
DB_WRITE_PASSWORD=password

DB_READ_HOST=localhost
DB_READ_PORT=5433
DB_READ_NAME=erp_core_read
DB_READ_USERNAME=postgres
DB_READ_PASSWORD=password
```

### RabbitMQ Configuration
Environment variables for RabbitMQ settings:
```env
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=admin
RABBITMQ_PASSWORD=admin123
RABBITMQ_VIRTUAL_HOST=/
```

### Redis Configuration
Environment variables for Redis settings:
```env
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=redis123
REDIS_DATABASE=0
REDIS_TIMEOUT=2000
```

## Usage Examples

### Database Repository Usage
```java
@Repository
public class UserRepository {
    
    @ReadOnlyRepository  // Routes to read database
    public List<User> findAllUsers() { ... }
    
    @WriteRepository     // Routes to write database
    public User save(User user) { ... }
    
    // Auto-routing based on method name
    public User findById(Long id) { ... }  // AUTO: READ
    public User save(User user) { ... }    // AUTO: WRITE
}
```

### RabbitMQ Messaging Usage
```java
@Service
public class UserService {
    
    @Autowired
    private MessagePublisherService messagePublisher;
    
    public void createUser(User user) {
        // Business logic...
        
        // Publish event
        messagePublisher.publishUserEvent("created", user);
    }
}

@Component
public class UserEventHandler {
    
    @RabbitListener(queues = "erp.queue.user")
    public void handleUserEvent(MessageWrapper message) {
        // Handle user events...
    }
}
```

### Redis Caching Usage
```java
@Service
public class ProductService {
    
    @Autowired
    private RedisCacheService cacheService;
    
    @Cacheable(value = "products", key = "#id")
    public Product getProduct(Long id) {
        // This will be cached automatically
        return productRepository.findById(id);
    }
    
    public void updateProductPrice(Long productId, BigDecimal price) {
        // Manual cache operations
        cacheService.set("product:price:" + productId, price, 3600);
    }
}
```

## Monitoring and Health Checks

### Health Check Endpoint
```bash
GET /actuator/health
```

Response includes status for:
- Database connectivity
- Redis connectivity  
- RabbitMQ connectivity

### Application Monitoring
- Spring Boot Actuator endpoints enabled
- Custom health indicators for all services
- Comprehensive logging for debugging

## Development

### Running Tests
```bash
./mvnw test
```

### Building Application
```bash
./mvnw clean package
```

### Docker Build
```bash
docker build -t erp-core .
```

## Architecture

### Database Layer
- Read/Write separation with automatic routing
- Connection pooling with HikariCP
- JPA repositories with custom annotations

### Messaging Layer
- Topic-based routing with RabbitMQ
- Dead letter queues for error handling
- JSON serialization with retry mechanisms

### Caching Layer
- Redis with Spring Cache integration
- Multiple data structure support
- Custom cache service for advanced operations

### Configuration Layer
- Environment-based configuration
- Property classes for type safety
- Docker Compose for local development
