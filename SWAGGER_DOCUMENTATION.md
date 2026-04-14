# Swagger/OpenAPI Documentation Guide

## Overview

This e-commerce API now includes comprehensive Swagger/OpenAPI 3.0 documentation. Swagger provides interactive API documentation that allows you to explore and test all endpoints directly from the browser.

## Accessing Swagger UI

Once the application is running, you can access the interactive Swagger documentation at:

```
http://localhost:8080/swagger-ui.html
```

Or alternative URLs:
- `http://localhost:8080/swagger-ui/` (with trailing slash)
- `http://localhost:8080/api-docs` (JSON format)

## Swagger Features

### 1. **Interactive Endpoint Testing**
- Click on any endpoint to expand and see details
- Try out endpoints directly from the Swagger UI
- See real request and response examples

### 2. **Parameter Documentation**
- All parameters are clearly documented
- Shows parameter type, description, and whether it's required
- Request body examples are provided

### 3. **Response Examples**
- View expected responses for all status codes
- See response schema and structure
- Understand error responses

### 4. **API Organization**
Endpoints are organized into tags for easy navigation:
- **User Management** - User registration, authentication, and profile management
- **Category Management** - Product category operations
- **Product Management** - Product CRUD and inventory management
- **Shopping Cart** - Cart operations and item management
- **Order Management** - Order processing, tracking, and updates
- **API Information** - Health checks and API metadata

## Using Swagger UI

### Testing an Endpoint

1. **Navigate to Swagger UI**: Open `http://localhost:8080/swagger-ui.html`

2. **Find the endpoint**: Browse through the tags or use the search function

3. **Expand the endpoint**: Click on the endpoint name

4. **View details**:
   - Endpoint description
   - Parameters required
   - Request body schema
   - Response schemas

5. **Test the endpoint**:
   - Click "Try it out" button
   - Fill in required parameters
   - Add request body if needed
   - Click "Execute"

6. **Review response**:
   - View HTTP status code
   - See response body
   - Check response headers

### Example: Register a User

1. Find "User Management" tag
2. Click on `POST /api/users/register`
3. Click "Try it out"
4. Fill in example data:
   ```json
   {
     "name": "John Doe",
     "email": "john@example.com",
     "password": "password123",
     "phone": "1234567890",
     "address": "123 Main St",
     "city": "New York",
     "state": "NY",
     "postalCode": "10001",
     "country": "USA"
   }
   ```
5. Click "Execute"
6. View the response with the created user ID

## API Documentation Structure

### User Management Endpoints
```
POST   /api/users/register          - Register a new user
GET    /api/users/login             - Login with email and password
GET    /api/users                   - List all users
GET    /api/users/{id}              - Get user by ID
GET    /api/users/email/{email}    - Get user by email
GET    /api/users/search/{name}    - Search users by name
PUT    /api/users/{id}              - Update user profile
DELETE /api/users/{id}              - Delete user account
```

### Category Management Endpoints
```
POST   /api/categories              - Create new category
GET    /api/categories              - List all categories
GET    /api/categories/{id}         - Get category by ID
GET    /api/categories/name/{name}  - Get category by name
GET    /api/categories/search/{term}- Search categories
PUT    /api/categories/{id}         - Update category
DELETE /api/categories/{id}         - Delete category
```

### Product Management Endpoints
```
POST   /api/products                - Create new product
GET    /api/products                - List all products
GET    /api/products/{id}           - Get product by ID
GET    /api/products/sku/{sku}      - Get product by SKU
GET    /api/products/search/{name}  - Search products
GET    /api/products/category/{id}  - Get products by category
GET    /api/products/active/all     - Get active products
PUT    /api/products/{id}           - Update product
DELETE /api/products/{id}           - Delete product
```

### Shopping Cart Endpoints
```
GET    /api/cart/user/{userId}              - Get user's cart
POST   /api/cart/add/{userId}               - Add item to cart
PUT    /api/cart/update/{userId}/{productId} - Update item quantity
DELETE /api/cart/remove/{userId}/{productId} - Remove item from cart
DELETE /api/cart/clear/{userId}             - Clear entire cart
```

### Order Management Endpoints
```
POST   /api/orders/checkout/{userId}        - Create order from cart
GET    /api/orders                          - List all orders
GET    /api/orders/{id}                     - Get order by ID
GET    /api/orders/number/{orderNumber}     - Get order by number
GET    /api/orders/user/{userId}            - Get user's orders
GET    /api/orders/status/{status}          - Get orders by status
PUT    /api/orders/{id}/status              - Update order status
PUT    /api/orders/{id}/shipping            - Update shipping details
PUT    /api/orders/{id}/cancel              - Cancel order
```

### API Information Endpoints
```
GET    /api/health                  - API health check
GET    /api/info                    - API information
```

## OpenAPI Specification File

The OpenAPI specification is available in JSON format:

```
http://localhost:8080/v3/api-docs
```

You can use this URL to:
- Generate client SDKs
- Import into Postman
- Use with other documentation tools
- Integrate with API testing frameworks

### Example: Import into Postman

1. Open Postman
2. Click "Import"
3. Paste: `http://localhost:8080/v3/api-docs`
4. Select "OpenAPI 3.0 with Postman Extensions"
5. Click "Import"
6. Now you have all endpoints in Postman

## Swagger Configuration

The Swagger/OpenAPI configuration is defined in:
```
src/main/java/com/ecommapi/ecomm/config/SwaggerConfig.java
```

### Customizing Swagger Documentation

You can customize the API documentation by editing the `SwaggerConfig` class:

```java
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        // Configure API title, description, version
        // Set contact information
        // Define server URLs
        // etc.
    }
}
```

## Common Swagger Operations

### View Request/Response Schemas
- Schemas are defined under each endpoint
- Shows all required and optional fields
- Display field types and constraints

### Authorization (if implemented)
- Swagger supports security definitions
- Examples: API keys, OAuth2, JWT
- Can be configured in `SwaggerConfig`

### Media Types
- Shows supported content types (JSON, XML, etc.)
- Currently API uses `application/json`

## Best Practices

### When Using Swagger UI:

1. **Start with health check**: `/api/health` confirms API is running
2. **Create entities first**: Users → Categories → Products
3. **Test cart operations**: Add items, view cart, update quantities
4. **Execute checkout**: Create orders from cart
5. **Track orders**: Check order status and details

### For Integration Testing:

1. Use the `curl` commands shown in Swagger responses
2. Copy-paste JSON examples from Swagger
3. Test error scenarios (404, 400, etc.)
4. Verify response schemas match documentation

### For Mobile/Frontend Development:

1. Use the OpenAPI JSON spec to generate client libraries
2. Tools like Swagger Codegen can generate SDKs
3. Swagger definitions keep API and documentation in sync

## Troubleshooting Swagger

### Swagger UI not loading?

1. Ensure application is running: `./gradlew bootRun`
2. Check dependency in `build.gradle`:
   ```gradle
   implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.0.2'
   ```
3. Clear browser cache and refresh
4. Try alternate URL: `http://localhost:8080/swagger-ui/`

### Endpoints not showing in Swagger?

1. Ensure `@Tag`, `@Operation`, `@ApiResponse` annotations are present
2. Rebuild project: `./gradlew clean build`
3. Restart application: `./gradlew bootRun`

### Request body not showing?

1. Ensure `@RequestBody` annotation is used
2. Check DTO classes have proper getters/setters
3. Add `@Schema` annotations to DTO fields if needed

## Swagger Annotations Guide

### Common Annotations Used

```java
@Tag(name = "...", description = "...")
    // Organizes endpoints into logical groups

@Operation(summary = "...", description = "...")
    // Documents a single endpoint

@Parameter(name = "...", description = "...")
    // Documents a parameter

@ApiResponse(responseCode = "...", description = "...")
    // Documents response codes

@RequestBody
    // Indicates endpoint accepts a request body

@PathVariable
// Indicates a path parameter

@RequestParam
    // Indicates a query parameter
```

## Generating SDKs from OpenAPI

You can use the OpenAPI specification to generate client SDKs:

### Using Swagger Codegen:

```bash
# Generate Java client
swagger-codegen generate -i http://localhost:8080/v3/api-docs \
  -l java -o ./generated-java-client

# Generate Python client
swagger-codegen generate -i http://localhost:8080/v3/api-docs \
  -l python -o ./generated-python-client

# Generate TypeScript client
swagger-codegen generate -i http://localhost:8080/v3/api-docs \
  -l typescript-angular -o ./generated-ts-client
```

### Using OpenAPI Generator:

```bash
# Generate TypeScript Axios client
openapi-generator-cli generate -i http://localhost:8080/v3/api-docs \
  -g typescript-axios -o ./generated-client
```

## API Documentation Standards

This implementation follows:
- **OpenAPI 3.0** specification
- **REST API** design principles
- **HTTP Status Codes** best practices
- **JSON** request/response format

## Next Steps

1. **Visit Swagger UI**: `http://localhost:8080/swagger-ui.html`
2. **Explore endpoints**: Browse through each tag
3. **Test endpoints**: Use "Try it out" feature
4. **Generate clients**: Use OpenAPI spec for SDK generation
5. **Integrate with frontend**: Use generated clients in your applications

## Resources

- **OpenAPI Specification**: https://spec.openapis.org/oas/v3.0.0
- **SpringDoc OpenAPI**: https://springdoc.org/
- **Swagger UI**: https://swagger.io/tools/swagger-ui/
- **OpenAPI Generator**: https://openapi-generator.tech/

## Support

For questions about the API:
- Check Swagger UI documentation
- Review [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)
- Check [QUICK_REFERENCE.md](./QUICK_REFERENCE.md)
- Review endpoint implementations in controller classes

---

**Swagger is always synchronized with your API code!**
When you add new endpoints or modify existing ones, update the Swagger annotations and the documentation automatically updates.

**Version**: 1.0.0  
**Last Updated**: 2024
