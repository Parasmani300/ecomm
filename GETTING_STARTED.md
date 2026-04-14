# 🚀 Getting Started - 5 Minutes Setup

Follow these steps to get your e-commerce API running in 5 minutes!

## Step 1: Prerequisites (2 minutes)

### Check Java Installation
```bash
java -version
# Should show: Java version 21 or higher
```

### Check Gradle Installation
```bash
gradle -v
# Should show: Gradle 8.0 or higher
```

### Check MySQL Installation
```bash
mysql --version
# Should show: MySQL 8.0 or higher
```

**Need to install? Download:**
- Java 21 from: https://www.oracle.com/java/technologies/downloads/
- MySQL from: https://dev.mysql.com/downloads/mysql/
- Gradle (comes with project, no install needed)

---

## Step 2: MySQL Database Setup (2 minutes)

### Open MySQL Command Line
```bash
mysql -u root -p
# Enter your MySQL password
```

### Create Database
```sql
CREATE DATABASE IF NOT EXISTS ecommerce_db;
EXIT;
```

### ✅ Database Created!

---

## Step 3: Configure Application (1 minute)

### Edit Configuration File
Open: `src/main/resources/application.properties`

Find:
```properties
spring.datasource.username=root
spring.datasource.password=root
```

Update with your MySQL credentials:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

**Save the file!**

---

## Step 4: Start the Application (0 minutes - Automated!)

### Open Terminal in Project Directory
```bash
cd ecomm/demo
```

### Run the Application
```bash
./gradlew bootRun
```

**Or on Windows:**
```bash
gradlew.bat bootRun
```

### ✅ Wait for startup message:
```
Started DemoApplication in X.XXX seconds
```

---

## Step 5: Test the API (Verify it works!)

### Health Check
Open in browser or terminal:
```bash
curl http://localhost:8080/api/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "message": "E-Commerce API is running",
  "version": "1.0.0"
}
```

### Get API Info
```bash
curl http://localhost:8080/api/info
```

---

## 🎉 Quick Test - Create Your First Entries

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Demo User",
    "email": "demo@example.com",
    "password": "password123",
    "phone": "1234567890"
  }'
```

**Save the returned `id` value** (e.g., `1`)

### 2. Create a Category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices"
  }'
```

**Save the returned `id` value** (e.g., `1`)

### 3. Create a Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Laptop",
    "description": "A test laptop",
    "price": 999.99,
    "stockQuantity": 10,
    "sku": "LAPTOP-001",
    "categoryId": 1,
    "isActive": true
  }'
```

**Save the returned `id` value** (e.g., `1`)

### 4. Add Item to Cart
Replace `{userId}` and `{productId}` with actual IDs:
```bash
curl -X POST http://localhost:8080/api/cart/add/1 \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 5. View Your Cart
```bash
curl http://localhost:8080/api/cart/user/1
```

### 6. Create Order
```bash
curl -X POST http://localhost:8080/api/orders/checkout/1 \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": "123 Main St, New York, NY 10001",
    "billingAddress": "123 Main St, New York, NY 10001",
    "shippingMethod": "Express Shipping"
  }'
```

### 7. View Your Orders
```bash
curl http://localhost:8080/api/orders/user/1
```

---

## 📊 Using Sample Data (Optional)

To load pre-made sample data:

### Method 1: Via MySQL Command Line
```bash
mysql -u root -p ecommerce_db < SAMPLE_DATA.sql
```

### Method 2: Via MySQL Workbench
1. Open SAMPLE_DATA.sql file
2. Execute the script
3. Refresh your database

---

## 🔧 Troubleshooting

### Issue: "Connection refused"
**Problem:** MySQL not running
**Solution:**
```bash
# Windows
net start MySQL80

# macOS
brew services start mysql

# Linux
sudo service mysql start
```

### Issue: "Access denied for user 'root'"
**Problem:** Wrong MySQL password
**Solution:** Update credentials in `application.properties`

### Issue: "Port 8080 already in use"
**Problem:** Another app using port 8080
**Solution:** Edit `application.properties`:
```properties
server.port=8081
```

### Issue: "build FAILED"
**Problem:** Build error
**Solution:**
```bash
./gradlew clean
./gradlew build
./gradlew bootRun
```

---

## 📚 Next Steps

1. **Read Full Documentation:** [README.md](./README.md)
2. **API Endpoints Reference:** [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)
3. **Quick API Reference:** [QUICK_REFERENCE.md](./QUICK_REFERENCE.md)
4. **Load Sample Data:** Run [SAMPLE_DATA.sql](./SAMPLE_DATA.sql)

---

## 🌐 Access the API

| Resource | URL |
|----------|-----|
| API Base | `http://localhost:8080/api` |
| Health Check | `http://localhost:8080/api/health` |
| API Info | `http://localhost:8080/api/info` |
| Users | `http://localhost:8080/api/users` |
| Categories | `http://localhost:8080/api/categories` |
| Products | `http://localhost:8080/api/products` |
| Cart | `http://localhost:8080/api/cart` |
| Orders | `http://localhost:8080/api/orders` |

---

## 📋 Development Checklist

- [ ] Java 21 installed
- [ ] MySQL installed and running
- [ ] MySQL database created
- [ ] Application credentials configured
- [ ] Application started successfully
- [ ] Health check endpoint responds
- [ ] User created successfully
- [ ] Product created successfully
- [ ] Order created successfully

---

## 🛠️ IDE Setup (Optional)

### IntelliJ IDEA / VS Code
1. Open the project folder
2. Maven/Gradle will auto-detect
3. Click "Build Project"
4. Right-click `DemoApplication.java` → Run

### Eclipse
1. File → Import → Existing Gradle Project
2. Select project folder
3. Click Finish
4. Run as Java Application

---

## 🎓 Learning Resources

- Spring Boot: https://spring.io/projects/spring-boot
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- REST API Design: https://restfulapi.net/
- MySQL: https://dev.mysql.com/doc/

---

## 📞 Common Commands

```bash
# Start application
./gradlew bootRun

# Build jar
./gradlew build

# Run tests
./gradlew test

# Clean build
./gradlew clean

# Check dependencies
./gradlew dependencies
```

---

## ✅ Verification Checklist

After running the application:

```bash
# Test 1: Health Check
curl http://localhost:8080/api/health
# Expected: {"status":"UP",...}

# Test 2: Get All Users
curl http://localhost:8080/api/users
# Expected: [] (empty array) or list of users

# Test 3: Get All Products
curl http://localhost:8080/api/products
# Expected: [] (empty array) or list of products

# Test 4: Get All Orders
curl http://localhost:8080/api/orders
# Expected: [] (empty array) or list of orders
```

---

## 🎯 You're All Set! 🎉

Your e-commerce API is now running! 

**Start exploring:**
- Create users, products, and categories
- Build shopping carts
- Place orders
- Track order status

**For detailed information, check:**
- [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) - Complete API reference
- [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) - Quick lookup
- [README.md](./README.md) - Project overview

**Happy coding! 💻**

---

**Questions?** Check the troubleshooting section above or review the full documentation.

**Version:** 1.0.0  
**Last Updated:** 2024
