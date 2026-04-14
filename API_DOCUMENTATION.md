# E-Commerce API Documentation

## Overview
This is a complete REST API for a daily e-commerce application built with Spring Boot and MySQL database. It provides endpoints for managing users, products, categories, shopping cart, and orders.

## Prerequisites
- Java 21
- MySQL Server 8.0+
- Gradle 8.0+

## Setup Instructions

### 1. Database Setup
Before running the application, create a MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;
```

The application will automatically create all tables on first run.

### 2. Update Database Credentials
Edit `src/main/resources/application.properties`:
- Change `spring.datasource.username=root` to your MySQL username
- Change `spring.datasource.password=root` to your MySQL password

### 3. Build and Run
```bash
# Using Gradle
./gradlew build
./gradlew bootRun

# Or run directly
gradle bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### Health & Info Endpoints

#### Check API Health
```
GET /api/health
```
Response:
```json
{
  "status": "UP",
  "message": "E-Commerce API is running",
  "version": "1.0.0"
}
```

#### Get API Information
```
GET /api/info
```

---

## User Management (`/api/users`)

### Register User
```
POST /api/users/register
Content-Type: application/json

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

### Login User
```
GET /api/users/login?email=john@example.com&password=password123
```

### Get User by ID
```
GET /api/users/{userId}
```

### Get User by Email
```
GET /api/users/email/{email}
```

### Get All Users
```
GET /api/users
```

### Search Users by Name
```
GET /api/users/search/{name}
```

### Update User
```
PUT /api/users/{userId}
Content-Type: application/json

{
  "name": "Jane Doe",
  "phone": "9876543210",
  "address": "456 Oak Ave"
}
```

### Delete User
```
DELETE /api/users/{userId}
```

---

## Category Management (`/api/categories`)

### Create Category
```
POST /api/categories
Content-Type: application/json

{
  "name": "Electronics",
  "description": "Electronic devices and gadgets"
}
```

### Get All Categories
```
GET /api/categories
```

### Get Category by ID
```
GET /api/categories/{categoryId}
```

### Get Category by Name
```
GET /api/categories/name/{categoryName}
```

### Search Categories
```
GET /api/categories/search/{searchTerm}
```

### Update Category
```
PUT /api/categories/{categoryId}
Content-Type: application/json

{
  "name": "Updated Category Name",
  "description": "Updated description"
}
```

### Delete Category
```
DELETE /api/categories/{categoryId}
```

---

## Product Management (`/api/products`)

### Create Product
```
POST /api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stockQuantity": 50,
  "sku": "LAPTOP-001",
  "imageUrl": "https://example.com/laptop.jpg",
  "categoryId": 1,
  "isActive": true
}
```

### Get All Products
```
GET /api/products
```

### Get Product by ID
```
GET /api/products/{productId}
```

### Get Product by SKU
```
GET /api/products/sku/{sku}
```

### Search Products by Name
```
GET /api/products/search/{productName}
```

### Get Products by Category
```
GET /api/products/category/{categoryId}
```

### Get Active Products
```
GET /api/products/active/all
```

### Update Product
```
PUT /api/products/{productId}
Content-Type: application/json

{
  "name": "Updated Product Name",
  "price": 899.99,
  "stockQuantity": 45,
  "description": "Updated description",
  "isActive": true
}
```

### Delete Product
```
DELETE /api/products/{productId}
```

---

## Shopping Cart (`/api/cart`)

### Get User's Cart
```
GET /api/cart/user/{userId}
```

### Add Item to Cart
```
POST /api/cart/add/{userId}
Content-Type: application/json

{
  "productId": 1,
  "quantity": 2
}
```

### Update Cart Item Quantity
```
PUT /api/cart/update/{userId}/{productId}?quantity=5
```

### Remove Item from Cart
```
DELETE /api/cart/remove/{userId}/{productId}
```

### Clear Entire Cart
```
DELETE /api/cart/clear/{userId}
```

---

## Order Management (`/api/orders`)

### Create Order (Checkout)
```
POST /api/orders/checkout/{userId}
Content-Type: application/json

{
  "shippingAddress": "123 Main St, New York, NY 10001",
  "billingAddress": "123 Main St, New York, NY 10001",
  "shippingMethod": "Express Shipping"
}
```

### Get All Orders
```
GET /api/orders
```

### Get Order by ID
```
GET /api/orders/{orderId}
```

### Get Order by Order Number
```
GET /api/orders/number/{orderNumber}
```

### Get User's Orders
```
GET /api/orders/user/{userId}
```

### Get Orders by Status
```
GET /api/orders/status/{status}
```

Valid statuses: `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `RETURNED`

### Update Order Status
```
PUT /api/orders/{orderId}/status?status=SHIPPED
```

### Update Shipping Details
```
PUT /api/orders/{orderId}/shipping
Content-Type: application/json

{
  "shippingAddress": "456 Oak Ave, Boston, MA 02101",
  "shippingMethod": "Standard Shipping",
  "trackingNumber": "TRK123456789"
}
```

### Cancel Order
```
PUT /api/orders/{orderId}/cancel
```

---

## Order Statuses
- **PENDING**: Order received, awaiting confirmation
- **CONFIRMED**: Order confirmed by seller
- **PROCESSING**: Order being prepared for shipment
- **SHIPPED**: Order dispatched to customer
- **DELIVERED**: Order delivered to customer
- **CANCELLED**: Order cancelled by user or seller
- **RETURNED**: Order returned by customer

---

## Error Responses

All error responses follow this format:
```json
{
  "message": "Error description"
}
```

### HTTP Status Codes
- `200 OK`: Request successful
- `201 Created`: Resource created successfully
- `400 Bad Request`: Invalid request data
- `401 Unauthorized`: Authentication failed
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server error

---

## Sample Workflow

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "phone": "1234567890"
  }'
```

### 2. Create a Category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices"
  }'
```

### 3. Create a Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "price": 999.99,
    "stockQuantity": 50,
    "categoryId": 1
  }'
```

### 4. Add Item to Cart
```bash
curl -X POST http://localhost:8080/api/cart/add/1 \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 5. Checkout and Create Order
```bash
curl -X POST http://localhost:8080/api/orders/checkout/1 \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": "123 Main St, New York, NY 10001",
    "billingAddress": "123 Main St, New York, NY 10001",
    "shippingMethod": "Express Shipping"
  }'
```

---

## Features Implemented

✅ User Registration & Authentication
✅ User Profile Management
✅ Category Management (CRUD)
✅ Product Management (CRUD)
✅ Product Search & Filtering
✅ Shopping Cart Management
✅ Order Creation & Management
✅ Order Status Tracking
✅ Shipping Information Management
✅ Order Cancellation
✅ Error Handling & Validation
✅ Cross-Origin Resource Sharing (CORS)

---

## Database Schema

The application automatically creates the following tables:
- `users` - User/Customer data
- `categories` - Product categories
- `products` - Product information
- `carts` - Shopping carts
- `cart_items` - Items in shopping carts
- `orders` - Customer orders
- `order_items` - Items in orders

---

## Security Notes

⚠️ **Important**: This is a development version. For production:
- Implement proper password hashing (BCrypt)
- Add JWT authentication
- Implement authorization/role-based access control
- Add request validation
- Implement rate limiting
- Use HTTPS
- Add logging and monitoring

---

## Future Enhancements

- Payment gateway integration
- Email notifications
- Order reviews and ratings
- Wishlist functionality
- Product recommendations
- Admin dashboard
- Inventory management
- Multiple payment options
- Coupon/Discount codes
- User addresses book

---

## Support

For issues or questions, please refer to the error messages in the API responses or check the server logs.

**API Base URL**: `http://localhost:8080`

**Version**: 1.0.0
