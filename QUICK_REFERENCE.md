# API Quick Reference Guide

## Base URL
```
http://localhost:8080/api
```

## Color Legend
- 🟢 GET (Retrieve)
- 🔵 POST (Create)
- 🟡 PUT (Update)
- 🔴 DELETE (Delete)

---

## Health & Info
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🟢 | `GET /health` | Check API health |
| 🟢 | `GET /info` | Get API information |

---

## User Management (`/users`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🔵 | `POST /users/register` | Register new user |
| 🟢 | `GET /users/login?email=...&password=...` | Login user |
| 🟢 | `GET /users` | List all users |
| 🟢 | `GET /users/{id}` | Get user by ID |
| 🟢 | `GET /users/email/{email}` | Get user by email |
| 🟢 | `GET /users/search/{name}` | Search users by name |
| 🟡 | `PUT /users/{id}` | Update user profile |
| 🔴 | `DELETE /users/{id}` | Delete user |

### Request Body (Register/Update)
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

---

## Category Management (`/categories`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🔵 | `POST /categories` | Create category |
| 🟢 | `GET /categories` | List all categories |
| 🟢 | `GET /categories/{id}` | Get category by ID |
| 🟢 | `GET /categories/name/{name}` | Get category by name |
| 🟢 | `GET /categories/search/{term}` | Search categories |
| 🟡 | `PUT /categories/{id}` | Update category |
| 🔴 | `DELETE /categories/{id}` | Delete category |

### Request Body
```json
{
  "name": "Electronics",
  "description": "Electronic devices and gadgets"
}
```

---

## Product Management (`/products`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🔵 | `POST /products` | Create product |
| 🟢 | `GET /products` | List all products |
| 🟢 | `GET /products/{id}` | Get product by ID |
| 🟢 | `GET /products/sku/{sku}` | Get product by SKU |
| 🟢 | `GET /products/search/{name}` | Search products |
| 🟢 | `GET /products/category/{categoryId}` | Get products by category |
| 🟢 | `GET /products/active/all` | Get active products |
| 🟡 | `PUT /products/{id}` | Update product |
| 🔴 | `DELETE /products/{id}` | Delete product |

### Request Body
```json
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

---

## Shopping Cart (`/cart`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🟢 | `GET /cart/user/{userId}` | Get user's cart |
| 🔵 | `POST /cart/add/{userId}` | Add item to cart |
| 🟡 | `PUT /cart/update/{userId}/{productId}?quantity=X` | Update item quantity |
| 🔴 | `DELETE /cart/remove/{userId}/{productId}` | Remove item from cart |
| 🔴 | `DELETE /cart/clear/{userId}` | Clear entire cart |

### Request Body (Add Item)
```json
{
  "productId": 1,
  "quantity": 2
}
```

---

## Order Management (`/orders`)
| Method | Endpoint | Purpose |
|--------|----------|---------|
| 🔵 | `POST /orders/checkout/{userId}` | Create order from cart |
| 🟢 | `GET /orders` | List all orders |
| 🟢 | `GET /orders/{id}` | Get order by ID |
| 🟢 | `GET /orders/number/{orderNumber}` | Get order by number |
| 🟢 | `GET /orders/user/{userId}` | Get user's orders |
| 🟢 | `GET /orders/status/{status}` | Get orders by status |
| 🟡 | `PUT /orders/{id}/status?status=X` | Update order status |
| 🟡 | `PUT /orders/{id}/shipping` | Update shipping info |
| 🟡 | `PUT /orders/{id}/cancel` | Cancel order |

### Request Body (Checkout)
```json
{
  "shippingAddress": "123 Main St, New York, NY 10001",
  "billingAddress": "123 Main St, New York, NY 10001",
  "shippingMethod": "Express Shipping"
}
```

### Request Body (Update Shipping)
```json
{
  "shippingAddress": "456 Oak Ave, Boston, MA 02101",
  "shippingMethod": "Standard Shipping",
  "trackingNumber": "TRK123456789"
}
```

### Valid Order Statuses
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                ↓
            CANCELLED
                ↓
             RETURNED
```

---

## HTTP Status Codes
| Code | Meaning |
|------|---------|
| 200 | ✅ OK - Request successful |
| 201 | ✅ Created - Resource created |
| 400 | ❌ Bad Request - Invalid data |
| 401 | ❌ Unauthorized - Auth failed |
| 404 | ❌ Not Found - Resource not found |
| 500 | ❌ Server Error |

---

## Error Response Format
```json
{
  "message": "Error description here"
}
```

---

## Common Examples

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "email": "john@example.com",
    "password": "pass123",
    "phone": "1234567890"
  }'
```

### 2. Create Category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices"
  }'
```

### 3. Create Product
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

### 4. Add to Cart
```bash
curl -X POST http://localhost:8080/api/cart/add/1 \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 5. Create Order
```bash
curl -X POST http://localhost:8080/api/orders/checkout/1 \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": "123 Main St, NY 10001",
    "billingAddress": "123 Main St, NY 10001",
    "shippingMethod": "Express"
  }'
```

### 6. Update Order Status
```bash
curl -X PUT "http://localhost:8080/api/orders/1/status?status=SHIPPED"
```

### 7. Get User Orders
```bash
curl -X GET http://localhost:8080/api/orders/user/1
```

### 8. Search Products
```bash
curl -X GET http://localhost:8080/api/products/search/laptop
```

---

## Testing Checklist

- [ ] Create user account
- [ ] Login with credentials
- [ ] Create product category
- [ ] Create product(s)
- [ ] View product list
- [ ] Search for products
- [ ] Add product to cart
- [ ] View cart contents
- [ ] Update cart item quantity
- [ ] Remove item from cart
- [ ] Checkout and create order
- [ ] View order details
- [ ] Update order status
- [ ] Get user order history
- [ ] Cancel an order

---

## Tips & Best Practices

### Data Validation
- Email must be valid and unique
- Passwords should be at least 6 characters
- Prices must be greater than 0
- Stock quantity must be non-negative
- Product SKU should be unique

### Authorization
- Users can view their own carts
- Users can create orders from their carts
- Users can view their order history
- *Note: Add role-based access control in production*

### Performance
- Use pagination for large data sets (future feature)
- Cache frequently accessed products
- Index database queries
- Use connection pooling

### Security
- Always use HTTPS in production
- Hash passwords (implement BCrypt)
- Validate all inputs
- Use JWT tokens for authentication
- Implement rate limiting

---

**For complete documentation, see [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)**

**API Version: 1.0.0**
