# Banking Application

A simple banking application built with Spring Boot, Angular, and MySQL.

## Features

- User Registration (Customer only)
- User Login (Admin and Customer)
- Role-based access control
- Admin Dashboard
- Customer Dashboard

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Node.js 16+ and npm
- MySQL 8.0+
- Angular CLI 16+

## Setup Instructions

### Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Update MySQL credentials in `src/main/resources/application.properties`:
```
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

3. Build and run the Spring Boot application:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will run on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Run the Angular application:
```bash
ng serve
```

The frontend will run on `http://localhost:4200`

## Default Admin Credentials

- Username: `admin`
- Password: `admin123`

## Database

The application will automatically create the database `banking_db` on first run. The admin user will be created automatically.

## API Endpoints

- POST `/api/auth/register` - Register a new customer
- POST `/api/auth/login` - Login (Admin or Customer)
- GET `/api/admin/dashboard` - Admin dashboard (requires ADMIN role)
- GET `/api/customer/dashboard` - Customer dashboard (requires CUSTOMER role)

