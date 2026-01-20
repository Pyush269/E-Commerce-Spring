# E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot featuring product management, shopping cart, order processing, and payment integration with webhook callbacks.

## 📋 Table of Contents

- [Architecture](#architecture)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Running the Applications](#running-the-applications)
- [API Documentation](#api-documentation)
- [Testing with Postman](#testing-with-postman)
- [Project Structure](#project-structure)

## 🏗️ Architecture

The system consists of two Spring Boot applications:

1. **E-Commerce API** (Port 8080) - Main application
2. **Mock Payment Service** (Port 8081) - Simulates payment gateway

```
┌─────────────┐      ┌──────────────────┐      ┌─────────────────────┐
│   Client    │─────▶│  E-Commerce API  │─────▶│  Mock Payment       │
│  (Postman)  │      │  (Port 8080)     │      │  Service (8081)     │
└─────────────┘      └──────────────────┘      └─────────────────────┘
                              ▲                           │
                              │      Webhook Callback     │
                              └───────────────────────────┘
```

## ✨ Features

- ✅ **Product Management**: Create and list products
- ✅ **Shopping Cart**: Add items, view cart, clear cart
- ✅ **Order Processing**: Create orders from cart with stock validation
- ✅ **Payment Integration**: Mock payment service with webhook callbacks
- ✅ **Order Status Updates**: Automatic status updates after payment
- ✅ **Stock Management**: Automatic stock deduction on order creation
- ✅ **Error Handling**: Comprehensive validation and error messages

## 🛠️ Tech Stack

- **Java**: 17
- **Spring Boot**: 3.2.1
- **Database**: MongoDB
- **Build Tool**: Maven
- **Dependencies**: Spring Web, Spring Data MongoDB, Lombok, Validation

## 📦 Prerequisites

1. **Java 17** or higher
2. **Maven** 3.6+
3. **MongoDB** running on `localhost:27017`

### Starting MongoDB

Using Docker:
```bash
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

Or install MongoDB locally from [mongodb.com](https://www.mongodb.com/try/download/community)

## 🚀 Installation & Setup

### 1. Clone or Extract the Project

```bash
cd "/home/piyush-kumar/Desktop/rust bakchodi"
```

### 2. Build Both Applications

#### E-Commerce API
```bash
cd ecommerce-api
./mvnw clean install
```

#### Mock Payment Service
```bash
cd ../mock-payment-service
./mvnw clean install
```

## ▶️ Running the Applications

You need to run both applications simultaneously in separate terminals.

### Terminal 1: Start Mock Payment Service

```bash
cd mock-payment-service
./mvnw spring-boot:run
```

The service will start on **http://localhost:8081**

### Terminal 2: Start E-Commerce API

```bash
cd ecommerce-api
./mvnw spring-boot:run
```

The API will start on **http://localhost:8080**

✅ Both applications should be running before testing!

## 📚 API Documentation

### Product APIs

#### Create Product
```http
POST http://localhost:8080/api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

#### Get All Products
```http
GET http://localhost:8080/api/products
```

### Cart APIs

#### Add to Cart
```http
POST http://localhost:8080/api/cart/add
Content-Type: application/json

{
  "userId": "user123",
  "productId": "<product-id>",
  "quantity": 2
}
```

#### Get User Cart
```http
GET http://localhost:8080/api/cart/user123
```

#### Clear Cart
```http
DELETE http://localhost:8080/api/cart/user123/clear
```

### Order APIs

#### Create Order
```http
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "userId": "user123"
}
```

#### Get Order Details
```http
GET http://localhost:8080/api/orders/<order-id>
```

### Payment APIs

#### Create Payment
```http
POST http://localhost:8080/api/payments/create
Content-Type: application/json

{
  "orderId": "<order-id>",
  "amount": 100000.0
}
```

## 🧪 Testing with Postman

### Complete Purchase Flow

1. **Create Products** (create 2-3 products)
2. **Add Items to Cart** (add multiple products)
3. **View Cart** (verify items are in cart)
4. **Create Order** (converts cart to order)
5. **Initiate Payment** (triggers payment processing)
6. **Wait 3 Seconds** (payment processes asynchronously)
7. **Check Order Status** (verify status changed to PAID)

### Using Postman Variables

Set these variables in Postman for easier testing:

- `baseUrl` = `http://localhost:8080`
- `userId` = `user123`
- `productId` = (copy from create product response)
- `orderId` = (copy from create order response)

### Import Postman Collection

A complete Postman collection is provided: `E-Commerce-API.postman_collection.json`

## 📁 Project Structure

### E-Commerce API
```
ecommerce-api/
├── src/main/java/com/ecommerce/
│   ├── config/
│   │   └── RestTemplateConfig.java
│   ├── controller/
│   │   ├── CartController.java
│   │   ├── OrderController.java
│   │   ├── PaymentController.java
│   │   └── ProductController.java
│   ├── dto/
│   │   ├── AddToCartRequest.java
│   │   ├── CartItemResponse.java
│   │   ├── CreateOrderRequest.java
│   │   ├── PaymentRequest.java
│   │   └── PaymentWebhookRequest.java
│   ├── model/
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── Payment.java
│   │   ├── Product.java
│   │   └── User.java
│   ├── repository/
│   │   ├── CartItemRepository.java
│   │   ├── OrderRepository.java
│   │   ├── PaymentRepository.java
│   │   ├── ProductRepository.java
│   │   └── UserRepository.java
│   ├── service/
│   │   ├── CartService.java
│   │   ├── OrderService.java
│   │   ├── PaymentService.java
│   │   └── ProductService.java
│   ├── webhook/
│   │   └── PaymentWebhookController.java
│   └── EcommerceApplication.java
└── src/main/resources/
    └── application.yaml
```

### Mock Payment Service
```
mock-payment-service/
├── src/main/java/com/payment/
│   ├── controller/
│   │   └── PaymentController.java
│   ├── dto/
│   │   ├── PaymentRequest.java
│   │   └── WebhookPayload.java
│   ├── service/
│   │   └── PaymentProcessingService.java
│   └── PaymentServiceApplication.java
└── src/main/resources/
    └── application.yaml
```

## 🔄 Order Flow

```
1. Create Products → 2. Add to Cart → 3. Create Order → 4. Make Payment
                                                               ↓
                                                        (3 sec delay)
                                                               ↓
5. Order Status PAID ← 4. Webhook Callback ← 3. Payment SUCCESS
```

## 🎯 Key Business Logic

### Stock Management
- Stock is validated when adding items to cart
- Stock is deducted when order is created
- If stock is insufficient, order creation fails

### Cart to Order Conversion
- All cart items are converted to order items
- Product prices are snapshot at time of order
- Cart is automatically cleared after order creation

### Payment Flow
1. Payment record created with status PENDING
2. Mock service called asynchronously
3. After 3 seconds, mock service calls webhook
4. Webhook updates payment status to SUCCESS
5. Order status automatically updated to PAID

## 🐛 Troubleshooting

### MongoDB Connection Error
- Ensure MongoDB is running on port 27017
- Check connection string in `application.yaml`

### Port Already in Use
- E-Commerce API uses port 8080
- Mock Payment Service uses port 8081
- Kill existing processes if ports are occupied

### Payment Webhook Not Working
- Ensure both applications are running
- Check logs for connection errors
- Verify webhook URL in mock service config

## 📝 Sample Test Data

### Products
```json
[
  { "name": "Laptop", "price": 50000.0, "stock": 10 },
  { "name": "Mouse", "price": 1000.0, "stock": 50 },
  { "name": "Keyboard", "price": 3000.0, "stock": 30 }
]
```

### User ID for Testing
```
user123
```

## 🎓 Assignment Notes

This project implements all mandatory requirements:
- ✅ Product listing
- ✅ Cart management
- ✅ Order creation
- ✅ Payment processing
- ✅ Webhook handling
- ✅ Order status updates

**Total Implementation**: 100% complete with mock payment service

---

Built with ❤️ using Spring Boot & MongoDB
