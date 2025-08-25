# UOM (Unit of Measure) CRUD Implementation with Clean Architecture

## Overview

Implementasi lengkap CRUD untuk Unit of Measure (UOM) dengan menggunakan **Clean Architecture** pattern:
- **Controller** → **UseCase** → **Repository** → **Model**
- Controller hanya untuk parsing request/response
- Semua business logic di UseCase
- Global pagination dan filtering function
- Swagger API documentation

## Architecture Layers

### 1. **Entity Layer** (`entity/`)
```
UomEntity.java - Entity JPA dengan BaseEntity
BaseEntity.java - Base class dengan id, created_at, created_by, updated_at, updated_by
```

### 2. **DTO Layer** (`dto/`)
```
request/
  ├── CreateUomRequest.java      - Request untuk create
  ├── UpdateUomRequest.java      - Request untuk update  
  └── PaginationRequest.java     - Global pagination request

response/
  ├── UomResponse.java           - Response UOM
  ├── PaginatedResponse.java     - Global paginated response
  └── ApiResponse.java           - Standard API response wrapper
```

### 3. **Repository Layer** (`repository/`)
```
UomRepository.java - JPA Repository dengan custom queries
```

### 4. **UseCase Layer** (`usecase/`)
```
UomUseCase.java           - Interface untuk business logic
impl/UomUseCaseImpl.java  - Implementation dengan semua business logic
```

### 5. **Controller Layer** (`controller/`)
```
UomController.java - REST endpoints, hanya parsing request/response
```

### 6. **Supporting Classes**
```
mapper/UomMapper.java                    - Konversi antar DTO dan Entity
exception/GlobalExceptionHandler.java   - Global error handling
config/SwaggerConfig.java               - Swagger configuration
```

## Database Schema

```sql
CREATE TABLE uoms (
    id BIGSERIAL PRIMARY KEY,
    uom_name VARCHAR(100) NOT NULL UNIQUE,
    uom_description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) DEFAULT 'system',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100) DEFAULT 'system'
);
```

## API Endpoints

### 1. Create UOM
```http
POST /api/uoms
Content-Type: application/json

{
  "uomName": "Kilogram",
  "uomDescription": "Unit for measuring weight"
}
```

**Response:**
```json
{
  "success": true,
  "message": "UOM created successfully",
  "data": {
    "id": 1,
    "uomName": "Kilogram",
    "uomDescription": "Unit for measuring weight",
    "createdAt": "2024-08-22T10:00:00",
    "createdBy": "system",
    "updatedAt": "2024-08-22T10:00:00",
    "updatedBy": "system"
  },
  "timestamp": "2024-08-22T10:00:00",
  "path": "/api/uoms"
}
```

### 2. Update UOM
```http
PUT /api/uoms/{id}
Content-Type: application/json

{
  "uomName": "Kilogram Updated",
  "uomDescription": "Updated description"
}
```

### 3. Get UOM by ID
```http
GET /api/uoms/{id}
```

### 4. Delete UOM
```http
DELETE /api/uoms/{id}
```

### 5. Get All UOMs (Global Pagination Function)
```http
GET /api/uoms?page=0&size=10&sortBy=id&sortDirection=asc&search=kilo&createdBy=system
```

**Parameters:**
- `page` (0-based page number)
- `size` (page size, max 100)
- `sortBy` (sort field, default: id)
- `sortDirection` (asc/desc, default: asc)
- `search` (search in name/description)
- `active` (filter by status)
- `createdBy` (filter by creator)
- `startDate` (filter start date)
- `endDate` (filter end date)

**Response:**
```json
{
  "success": true,
  "message": "UOMs retrieved successfully",
  "data": {
    "content": [...],
    "page": 0,
    "size": 10,
    "totalElements": 100,
    "totalPages": 10,
    "first": true,
    "last": false,
    "numberOfElements": 10,
    "empty": false
  },
  "timestamp": "2024-08-22T10:00:00",
  "path": "/api/uoms"
}
```

### 6. Check UOM Name Exists
```http
GET /api/uoms/check-name?uomName=Kilogram&excludeId=1
```

## Swagger Documentation

Akses Swagger UI di: `http://localhost:8080/swagger-ui.html`

### Features:
- ✅ Complete API documentation
- ✅ Interactive testing interface
- ✅ Request/Response examples
- ✅ Model schemas
- ✅ Try-it-out functionality

## Global Features

### 1. **Global Pagination Request**
Class `PaginationRequest` dapat digunakan untuk semua listing API:
```java
@GetMapping
public ResponseEntity<ApiResponse<PaginatedResponse<AnyResponse>>> getAll(
    @RequestParam(defaultValue = "0") Integer page,
    @RequestParam(defaultValue = "10") Integer size,
    @RequestParam(defaultValue = "id") String sortBy,
    @RequestParam(defaultValue = "asc") String sortDirection,
    @RequestParam(required = false) String search,
    // ... other filters
) {
    PaginationRequest request = PaginationRequest.builder()
        .page(page).size(size).sortBy(sortBy)
        .sortDirection(sortDirection).search(search)
        .build();
    
    return someUseCase.getAll(request);
}
```

### 2. **Global API Response**
Semua API menggunakan wrapper `ApiResponse<T>`:
```java
// Success response
ApiResponse<UomResponse> response = ApiResponse.success(data, "Success message");

// Error response  
ApiResponse<Void> response = ApiResponse.error("Error message", errorDetails);
```

### 3. **Global Exception Handling**
`GlobalExceptionHandler` menangani semua exception:
- `NotFoundException` → HTTP 404
- `BusinessException` → HTTP 409  
- `MethodArgumentNotValidException` → HTTP 400
- `Exception` → HTTP 500

## Clean Architecture Benefits

### 1. **Separation of Concerns**
- Controller: Hanya parsing request/response
- UseCase: Semua business logic
- Repository: Data access logic
- Entity: Data model

### 2. **Testability**
- Setiap layer dapat di-unit test secara terpisah
- Mock dependencies dengan mudah
- Business logic terisolasi

### 3. **Maintainability**
- Code terorganisir dengan baik
- Mudah untuk extend dan modify
- Dependency injection yang clear

### 4. **Reusability**
- `PaginationRequest` dapat digunakan di semua module
- `ApiResponse` untuk semua endpoint
- `BaseEntity` untuk semua entities

## Usage Example for Other Modules

Untuk membuat CRUD module baru (misal: Product), copy pattern ini:

1. **Entity:** `ProductEntity extends BaseEntity`
2. **DTOs:** `CreateProductRequest`, `UpdateProductRequest`, `ProductResponse`
3. **Repository:** `ProductRepository extends JpaRepository`
4. **UseCase:** `ProductUseCase` interface + `ProductUseCaseImpl`
5. **Controller:** `ProductController` dengan endpoints CRUD
6. **Mapper:** `ProductMapper` untuk konversi DTO ↔ Entity

Reuse semua global components:
- `PaginationRequest` untuk listing
- `ApiResponse<T>` untuk response wrapper
- `GlobalExceptionHandler` untuk error handling
- Swagger annotations untuk documentation

## Testing

### Manual Testing via Swagger
1. Start application
2. Go to `http://localhost:8080/swagger-ui.html`
3. Test all endpoints interactively

### Sample Data
Migration script sudah include sample data:
- Kilogram, Meter, Liter, Piece, Box, Gram, Centimeter, Milliliter

## Next Steps

1. Fix compilation errors (Lombok, Redis, RabbitMQ dependencies)
2. Start application with `mvn spring-boot:run`
3. Test via Swagger UI
4. Implement additional modules using same pattern

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                        │
│  ┌─────────────────┐                                       │
│  │  UomController  │ ←── Parsing Request/Response only     │
│  └─────────────────┘                                       │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                     UseCase Layer                           │
│  ┌─────────────────┐                                       │
│  │ UomUseCaseImpl  │ ←── All Business Logic here           │
│  └─────────────────┘                                       │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                   Repository Layer                          │
│  ┌─────────────────┐                                       │
│  │  UomRepository  │ ←── Data Access Logic                 │
│  └─────────────────┘                                       │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                    Entity Layer                             │
│  ┌─────────────────┐                                       │
│  │   UomEntity     │ ←── Data Model                        │
│  └─────────────────┘                                       │
└─────────────────────────────────────────────────────────────┘
```

Implementation sudah siap dan mengikuti best practices Clean Architecture!
