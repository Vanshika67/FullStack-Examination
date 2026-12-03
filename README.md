# StoreForge – Modular Storefront Generator

**Generate your own Spring Boot e-commerce application by selecting the modules you need.**

StoreForge is a full-stack web application that allows developers to build customized e-commerce storefronts by selecting individual modules. Based on the selected modules, the platform automatically generates an independent Java Spring Boot Maven project that can be downloaded as a ZIP file.

Instead of developing an entire e-commerce application from scratch, developers can select the required features and generate a ready-to-run project.

---

## Project Overview

StoreForge simplifies the process of creating e-commerce applications through a modular architecture.

Users can:
- Select from six different e-commerce modules.
- View module descriptions and dependencies.
- Validate module combinations.
- Configure their project name.
- Generate a customized Spring Boot application.
- Download the generated project as a ZIP file.
- Extract and run the generated application independently.

## Key Features

### 1. Modular Architecture
Choose the features required for your e-commerce application instead of generating unnecessary modules.

### 2. Dependency Validation
Automatically identify missing dependencies and prevent invalid module combinations.

### 3. Dynamic Project Generation
Generate a separate Spring Boot Maven project based on the selected modules.

### 4. ZIP Download
Download the complete generated project as a ZIP archive.

### 5. Independent Generated Application
The generated project contains its own source code, Maven configuration, resources, and application settings.

### 6. User-Friendly Dashboard
A React-based interface makes module selection and project generation simple.

---

## Available Modules

StoreForge provides six selectable modules:

| Module | Description | Dependencies |
|---|---|---|
| Products | Product catalogue and management | None |
| Accounts | User registration and authentication | None |
| Cart | Shopping cart functionality | Products, Accounts |
| Orders | Order creation and management | Cart, Accounts |
| Checkout | Checkout and mock payment | Cart, Accounts, Orders |
| Admin | Administrative dashboard | Products, Accounts, Orders |

### Module Dependency Structure

```text
PRODUCTS
   No Dependencies

ACCOUNTS
   No Dependencies

CART
   ├── PRODUCTS
   └── ACCOUNTS

ORDERS
   ├── CART
   └── ACCOUNTS

CHECKOUT
   ├── CART
   ├── ACCOUNTS
   └── ORDERS

ADMIN
   ├── PRODUCTS
   ├── ACCOUNTS
   └── ORDERS
```

The dependency engine also considers indirect dependencies.

For example, selecting CHECKOUT requires the dependencies of CART and ORDERS to be satisfied as well.

---

## Technology Stack

### Frontend
- React.js
- Vite
- JavaScript
- Axios
- React Router
- Tailwind CSS

### Backend
- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Hibernate
- Maven

### Database
- MySQL
- H2 Database (for local development, if configured)

### Project Generation
- Java
- Spring Boot
- Maven
- Thymeleaf
- ZIP file generation

---

## Project Architecture

The repository contains two main applications.

```text
StoreForge/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

**Backend:** Handles REST APIs, database operations, module validation, build management, and project generation.

**Frontend:** Provides the user interface for selecting modules, configuring builds, generating projects, and downloading ZIP files.

**Generated Project:** A separate Maven-based Spring Boot application created dynamically according to the selected modules.

---

## Database Design

StoreForge uses the following core entities:

| Entity | Purpose |
|---|---|
| Build | Stores project build information |
| Module | Stores available modules |
| ModuleDependency | Stores module dependency relationships |
| GenerationJob | Tracks project generation status |
| Artifact | Stores generated ZIP file information |

These entities help manage module selection, build creation, generation jobs, and downloadable artifacts.

---

## REST API Documentation

The backend exposes the following REST endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/modules` | Retrieve all available modules |
| POST | `/api/builds` | Create a new build |
| GET | `/api/builds/{id}` | Retrieve build information |
| POST | `/api/builds/{id}/generate` | Generate the selected project |
| GET | `/api/builds/{id}/zip` | Download generated ZIP |

### Example: Create Build

**Request:**

```http
POST /api/builds
Content-Type: application/json
```

```json
{
  "projectName": "MyStore",
  "selectedModules": [
    "PRODUCTS",
    "ACCOUNTS",
    "CART"
  ]
}
```

**Example Response:**

```json
{
  "success": true,
  "buildId": 1,
  "message": "Build created successfully"
}
```

*Actual response fields may vary depending on the backend implementation.*

---

## Installation and Setup

### Prerequisites

Install the following before running StoreForge:

- Java Development Kit (JDK) 21
- Apache Maven
- Node.js (LTS version)
- npm
- MySQL (if using MySQL configuration)
- Git

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate into the project:

```bash
cd StoreForge
```

### 2. Backend Setup

Navigate to the backend folder:

```bash
cd backend
```

Build the application:

```bash
mvn clean install
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open another terminal and navigate to the frontend folder:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Build the frontend:

```bash
npm run build
```

Start the development server:

```bash
npm run dev
```

Frontend runs at:

```text
http://localhost:5173
```

---

## Database Configuration

Configure the database in:

```text
backend/src/main/resources/application.properties
```

Example MySQL configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/storeforge
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

Make sure the `storeforge` database exists before starting the backend.

If H2 is configured for local development, use the H2 configuration provided in the application instead.

Never commit real database passwords or secrets to GitHub.

---

## How to Use StoreForge

Follow these steps to generate your own storefront:

1. Open the StoreForge web application.
2. Navigate to the module selection page.
3. Select the required e-commerce modules.
4. Review the dependency validation messages.
5. Enter your project name.
6. Create a new build.
7. Click the Generate Project button.
8. Wait for project generation to complete.
9. Download the generated ZIP file.
10. Extract the ZIP archive.
11. Open the generated project in your IDE.
12. Run the generated Spring Boot application.

The generated application is independent of the StoreForge generator application.

---

## Generated Project Structure

An example generated project may look like:

```text
MyStore/
│
├── pom.xml
├── README.md
│
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── storeforge/
        │           └── mystore/
        │               ├── MyStoreApplication.java
        │               ├── controller/
        │               ├── service/
        │               ├── repository/
        │               └── model/
        │
        └── resources/
            ├── application.properties
            ├── templates/
            └── static/
```

The actual generated structure depends on the selected modules and generator implementation.

---

## Team Members

This project was developed collaboratively as a full-stack development project.

| Team Member | Responsibility |
|---|---|
| Vanshika | Team Leader & Backend Development |
| Ronak Porwal | Frontend Development |
| Ayush | Database & Dependency Management |
| Rausan | Project Generator & ZIP Functionality |

---

## Future Enhancements

- More customizable e-commerce modules.
- Additional database support.
- Advanced authentication and authorization.
- Custom UI themes for generated storefronts.
- More payment gateway integrations.
- Docker-based project generation.
- Cloud deployment support.
- Project templates and reusable configurations.

---

## Project Objective

The main objective of StoreForge is to simplify Spring Boot application development by introducing a modular project generation approach.

It demonstrates the integration of frontend development, backend engineering, database management, dependency resolution, and automated source-code generation in one platform.

---

**StoreForge – Build Smart. Select Modules. Generate Applications.**
