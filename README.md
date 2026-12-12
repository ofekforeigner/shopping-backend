# Shopping Web App – Shopping Website Backend

## About the Project

Shopping Web App is an online shopping website backend developed using Java and Spring Boot.

The application provides REST APIs for user authentication, product management, favorites, and order processing.

The system uses JWT authentication to secure protected endpoints and JDBC to communicate with an H2 relational database.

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
- Add products to favorites.
- Remove products from favorites.
- Retrieve a user's favorite products.
- Prevent duplicate favorites.
- Favorites persist between sessions.

### Order Management
- Create and manage temporary orders (TEMP).
- Complete orders (CLOSE).
- Add, update, and remove products from orders.
- Automatically update product stock.
- Calculate order totals.
- Store shipping addresses.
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

## API Base URL

```text
http://localhost:8080/api
```

## Running the Project

1. Clone the repository.
2. Open the project in IntelliJ IDEA or another Java IDE.
3. Make sure Java is installed.
4. Run the application using Gradle:

```bash
./gradlew bootRun
```

On Windows:

```bash
gradlew.bat bootRun
```

The backend will start on port `8080`.

## H2 Database Console

The H2 console is available at:

```text
http://localhost:8080/h2-console
```

Use the database connection settings configured in `application.properties`.

## Authentication

Protected endpoints require a JWT token.

After logging in, include the token in the request header:

```text
Authorization: Bearer YOUR_TOKEN
```

## Developer

Developed as a full-stack shopping website project.