# E-Commerce REST API

A complete, production-ready e-commerce REST API built with **Spring Boot 4.0.5**, **Java 21**, and **MySQL**.

## 🚀 Quick Start

### Prerequisites
- Java 21
- MySQL 8.0+
- Gradle 8.0+

### Installation

1. **Clone/Download the project**
   ```bash
   cd ecomm
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE ecommerce_db;
   ```

3. **Configure Database Credentials**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
   spring.datasource.username=root      # Change to your username
   spring.datasource.password=root      # Change to your password
   ```

4. **Build and Run**
   ```bash
   ./gradlew bootRun
   ```

5. **Access the API**
   ```
   Base URL: http://localhost:8080
   Health Check: http://localhost:8080/api/health
   ```

## 📚 API Modules

### 1. **User Management** (`/api/users`)
- ✅ User Registration & Login
- ✅ Profile Management
- ✅ User Search
- ✅ Address Management

**Key Endpoints:**
- `POST /api/users/register` - Create new user
- `GET /api/users/login` - User login
- `GET /api/users/{id}` - Get user profile
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### 2. **Category Management** (`/api/categories`)
- ✅ Create & Manage Categories
- ✅ Search & Filter
- ✅ Category-Product Association

**Key Endpoints:**
- `POST /api/categories` - Create category
- `GET /api/categories` - List all categories
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### 3. **Product Management** (`/api/products`)
- ✅ CRUD Operations
- ✅ Stock Management
- ✅ Search & Filter
- ✅ Category-based Browsing

**Key Endpoints:**
- `POST /api/products` - Add product
- `GET /api/products` - List products
- `GET /api/products/search/{name}` - Search products
- `GET /api/products/category/{categoryId}` - Products by category
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

### 4. **Shopping Cart** (`/api/cart`)
- ✅ Add/Remove Items
- ✅ Quantity Management
- ✅ Total Price Calculation
- ✅ Cart Clearing

**Key Endpoints:**
- `GET /api/cart/user/{userId}` - View cart
- `POST /api/cart/add/{userId}` - Add to cart
- `PUT /api/cart/update/{userId}/{productId}` - Update quantity
- `DELETE /api/cart/remove/{userId}/{productId}` - Remove item
- `DELETE /api/cart/clear/{userId}` - Clear cart

### 5. **Order Management** (`/api/orders`)
- ✅ Checkout & Order Creation
- ✅ Order Tracking
- ✅ Status Management
- ✅ Shipping Information
- ✅ Order Cancellation

**Key Endpoints:**
- `POST /api/orders/checkout/{userId}` - Create order
- `GET /api/orders` - List all orders
- `GET /api/orders/{id}` - Get order details
- `GET /api/orders/user/{userId}` - User orders
- `PUT /api/orders/{id}/status` - Update status
- `PUT /api/orders/{id}/shipping` - Update shipping
- `PUT /api/orders/{id}/cancel` - Cancel order

## 🗄️ Database Schema

### Tables Created Automatically

```
users
├── id (Primary Key)
├── name, email, password
├── phone, address, city, state
├── postal_code, country
└── timestamps

categories
├── id (Primary Key)
├── name, description
└── timestamps

products
├── id (Primary Key)
├── name, description, price
├── stock_quantity, sku
├── image_url, is_active
├── category_id (Foreign Key)
└── timestamps

carts
├── id (Primary Key)
├── user_id (Foreign Key, Unique)
├── total_price
└── timestamps

cart_items
├── id (Primary Key)
├── cart_id (Foreign Key)
├── product_id (Foreign Key)
├── quantity, price_per_unit
└── added_at

orders
├── id (Primary Key)
├── user_id (Foreign Key)
├── order_number (Unique)
├── status, total_price
├── shipping/billing addresses
├── tracking_number
├── status dates (shipped, delivered)
└── timestamps

order_items
├── id (Primary Key)
├── order_id (Foreign Key)
├── product_id (Foreign Key)
├── quantity, price_at_purchase
└── subtotal
```

## 📋 Project Structure

```
src/main/java/com/ecommapi/ecomm/
├── controller/
│   ├── HomeController.java
│   ├── UserController.java
│   ├── CategoryController.java
│   ├── ProductController.java
│   ├── CartController.java
│   └── OrderController.java
├── entity/
│   ├── User.java
│   ├── Category.java
│   ├── Product.java
│   ├── Cart.java
│   ├── CartItem.java
│   ├── Order.java
│   └── OrderItem.java
├── repository/
│   ├── UserRepository.java
│   ├── CategoryRepository.java
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   ├── CartItemRepository.java
│   ├── OrderRepository.java
│   └── OrderItemRepository.java
└── dto/
    ├── UserDTO.java
    ├── CategoryDTO.java
    ├── ProductDTO.java
    ├── CartDTO.java
    ├── CartItemDTO.java
    ├── OrderDTO.java
    └── OrderItemDTO.java

src/main/resources/
├── application.properties
└── static/, templates/

docs/
├── API_DOCUMENTATION.md (Complete API Reference)
└── SAMPLE_DATA.sql (Sample data for testing)
```

## 🔄 Order Status Flow

```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                ↓
            CANCELLED ← (can cancel from PENDING)
                ↓
             RETURNED (after DELIVERED)
```

## 📝 Sample API Requests

### 1. Register User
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

### 2. Create Product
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

### 3. Add to Cart
```bash
curl -X POST http://localhost:8080/api/cart/add/1 \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 4. Checkout
```bash
curl -X POST http://localhost:8080/api/orders/checkout/1 \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": "123 Main St, NY 10001",
    "billingAddress": "123 Main St, NY 10001",
    "shippingMethod": "Express"
  }'
```

## 🔐 Security Recommendations

For production deployment:
- [ ] Implement BCrypt password hashing
- [ ] Add JWT token authentication
- [ ] Implement role-based access control (RBAC)
- [ ] Add request validation middleware
- [ ] Enable HTTPS/SSL
- [ ] Implement rate limiting
- [ ] Add request logging and monitoring
- [ ] Use environment variables for sensitive config

## 🚢 Deployment

### Build for Production
```bash
./gradlew build -Pprod

# JAR will be in build/libs/
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

## 📦 Dependencies

- Spring Boot 4.0.5
- Spring Data JPA
- Spring Web MVC
- MySQL Connector/J
- Gradle (Build Tool)
- Jakarta Persistence (JPA)
- Jakarta Validation

## 🐛 Troubleshooting

### Database Connection Error
- Verify MySQL is running
- Check credentials in `application.properties`
- Ensure `ecommerce_db` database exists

### Port Already in Use
```bash
# Use different port in application.properties
server.port=8081
```

### Build Fails
```bash
./gradlew clean build
```

## 📚 Full Documentation

See [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) for:
- Complete endpoint reference
- Request/response examples
- Error handling
- Status codes
- Sample workflow

## 🎯 Features

✅ RESTful API Design
✅ Spring Boot Best Practices
✅ MySQL Database Integration
✅ JPA/Hibernate ORM
✅ CRUD Operations
✅ Request Validation
✅ Error Handling
✅ CORS Support
✅ Automatic Schema Generation
✅ Timestamps (created/updated)
✅ Data Transfer Objects (DTOs)
✅ Repository Pattern
✅ Clean Code Architecture

## 📞 Future Enhancements

- Payment gateway integration (Stripe, PayPal)
- Email notifications
- User reviews & ratings
- Product recommendations
- Admin dashboard
- Advanced search & filters
- Wishlist feature
- Multiple payment methods
- Coupon/Discount system
- Analytics & reporting

## 📄 License

This project is open source and available for educational and commercial use.

## 👨‍💼 Author

Created for daily e-commerce application needs with complete REST API endpoints.

---

**Get Started:** Run `./gradlew bootRun` and visit `http://localhost:8080/api/health`

**API Version:** 1.0.0  
**Last Updated:** 2024
