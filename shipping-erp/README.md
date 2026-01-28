# Shipping Management System

A backend application developed with **Spring Boot** and **Oracle Database** for managing basic maritime shipping operations.  
This project was created as a personal learning project to practice backend development and database design.

---

## Overview

The application provides core functionalities for managing shipping-related data, such as customers, shipments, invoices, payments, and costs.

The project simulates a simplified real-world system and focuses on building REST APIs, database relationships, and business logic using Java and Spring Boot.

---

## Main Features

- Customer management (create, update, delete, view)
- Shipment management with basic status tracking
- Invoice generation for shipments
- Payment registration and tracking
- Cost management per shipment
- Simple data queries and summaries

---

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- Oracle Database (XE)
- Liquibase (database migrations)
- Lombok
- MapStruct
- Swagger / OpenAPI for API documentation

---

## API Documentation

Base URL: http://localhost:8080/api


Example endpoints:
- `/customers` – manage customers
- `/shipments` – manage shipments
- `/invoices` – manage invoices
- `/payments` – manage payments
- `/costs` – manage shipment costs

Swagger UI: http://localhost:8080/api/swagger-ui.html


---

## Database Structure

The database includes the following main tables:

- CUSTOMERS
- SHIPMENTS
- INVOICES
- PAYMENTS
- COSTS

Relationships between entities were designed to reflect a simplified shipping workflow.




