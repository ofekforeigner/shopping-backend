# Shpping Web App – Shopping Website Backend

## About the Project

Shpping Web App is an online shopping website backend developed using Java and Spring Boot.

The application provides REST APIs for user authentication, product management, favorites, and order processing.

The system uses JWT authentication to secure protected endpoints and Spring JDBC to communicate with an H2 relational database.

## Technologies

- Java
- Spring Boot
- Spring Security
- Spring JDBC
- Gradle
- H2 Database
- JWT (JSON Web Token)
- BCrypt Password Encryption
- REST API

## Main Features

### User Management
- User registration and login.
- Password encryption using BCrypt.
- JWT-based authentication.
- Retrieve and update user profile.
- Delete user account and associated data.

### Product Management
- Retrieve all available products.
- Search products by name.
- Retrieve product details.
- Manage product stock.
- Prevent ordering quantities exceeding available stock.

### Favorites
- Add and remove products from favorites.
- Retrieve a user's favorite products.
- Prevent duplicate favorites.
- Favorites persist between sessions.

### Order Management
- Create and manage temporary orders (TEMP).
- Complete orders (CLOSE).
- Add, update, and remove products from orders.
- Automatically update product stock.
- Calculate order totals.
- Manage shipping addresses.
- Allow only one temporary order per user.
- Restore stock when temporary orders are deleted.

## Database

The application uses an H2 relational database.

Main database tables:

- `users`
- `products`
- `favorites`
- `orders`
- `order_items`

Database initialization is performed using `schema.sql` and `data.sql`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register a new user |
| POST | `/api/users/login` | Login |
| GET | `/api/users/me` | Get current user |
| PUT | `/api/users/me` | Update profile |
| DELETE | `/api/users/me` | Delete account |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?name=` | Search products |
| GET | `/api/favorites` | Get favorites |
| POST | `/api/favorites/{productId}` | Add favorite |
| DELETE | `/api/favorites/{productId}` | Remove favorite |
| GET | `/api/orders` | Get current user's orders |
| POST | `/api/orders/items/{productId}` | Add product to order |
| PUT | `/api/orders/items/{productId}` | Update item quantity |
| DELETE | `/api/orders/items/{productId}` | Remove item |
| PUT | `/api/orders/{orderId}/shipping-address` | Update shipping address |
| POST | `/api/orders/checkout` | Complete temporary order |
| DELETE | `/api/orders/temp` | Delete temporary order |

## Running the Project

### Prerequisites
- Java (version compatible with the project's Gradle configuration).
- Git.

### Installation

Clone the repository:

```bash
git clone https://github.com/ofekforeigner/shopping-backend.git
```

Navigate to the project directory and run:

**Windows:**
```powershell
.\gradlew.bat bootRun
```

**Linux / macOS:**
```bash
./gradlew bootRun
```

The backend will start on:

`http://localhost:8080`

## H2 Database Console

The H2 console is available at:

`http://localhost:8080/console`

Use the database connection settings configured in `application.properties`.

## Authentication

Protected endpoints require a JWT token.

After logging in, include the token in the request header:

```text
Authorization: Bearer YOUR_TOKEN
```

## Frontend Repository

[Shpping Web App Frontend](https://github.com/ofekforeigner/shopping-frontend)

## Developer

Developed as a full-stack shopping website project.
