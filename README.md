# StockFlow

StockFlow is a web-based inventory management system designed to help businesses manage products, suppliers, categories, and stock movements.

The project is being developed using Spring Boot for the backend, MySQL for data storage, and HTML, CSS, and JavaScript for the frontend.

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven

### Frontend
- HTML
- CSS
- JavaScript

## Current Features

The initial backend entity structure has been implemented.

- Product management
- Category management
- Supplier management
- Stock movement tracking

## Entity Relationships

The application currently uses four main entities:

| Entity | Description |
|---|---|
| Product | Stores product details, including SKU, selling price, cost price, and available quantity. |
| Category | Groups products into categories. |
| Supplier | Stores supplier information and their associated products. |
| StockMovement | Records stock-in and stock-out operations for products. |

### Relationships

- One Category can have multiple Products.
- One Supplier can supply multiple Products.
- One Product can have multiple StockMovement records.

## Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/stockflow/stockflow/
    │       ├── entity/
    │       │   ├── Product.java
    │       │   ├── Category.java
    │       │   ├── Supplier.java
    │       │   ├── StockMovement.java
    │       │   └── MovementType.java
    │       └── StockflowApplication.java
    └── resources/
        └── application.properties
```

## Database Configuration

StockFlow uses MySQL.

Create a database named:

```sql
CREATE DATABASE stockflow_db;
```

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| DB_URL | MySQL connection URL |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |

Example connection URL:

```text
jdbc:mysql://localhost:3306/stockflow_db
```

Database credentials are supplied through environment variables rather than being stored directly in the project.

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/ayushjha-29/stockflow.git
```

2. Open the project in IntelliJ IDEA.

3. Configure the database environment variables.

4. Run `StockflowApplication.java`.

The backend will start on:

```text
http://localhost:8080
```

## Project Status

StockFlow is currently under development. The initial entity structure and database configuration are in place. Backend APIs and frontend functionality will be implemented in subsequent stages.