# Online Food Ordering System

Java Swing desktop application with MySQL JDBC backend for an academic individual project.

## Technology

- Java 17+
- Java Swing GUI
- MySQL database
- JDBC using MySQL Connector/J
- Modular OOP structure: `model`, `view`, `controller`, `database`, `utils`, `main`

## Project Structure

```text
src/
 ├── model/
 ├── view/
 ├── controller/
 ├── database/
 ├── utils/
 └── main/
database.sql
pom.xml
```

## Step-by-Step Execution Guide

1. Install JDK 17 or later.
2. Install MySQL Server.
3. Open MySQL Workbench or command line and run `database.sql`.
4. In `src/database/DBConnection.java`, update the MySQL username and password if your local credentials are not `root` / `root`.
5. Open the folder in IntelliJ IDEA, NetBeans, or any Maven-compatible IDE.
6. Run the application from `main.Main`.

With Maven:

```bash
mvn clean compile
mvn exec:java
```

## Default Login

Admin:

- Username: `admin`
- Password: `admin123`
- Role: `Admin`

Customers can register from the login screen.

## Features

- Login and registration with validation
- Customer dashboard with categories and search
- Food menu grid/card display
- Database-backed cart with quantity update and clear/remove actions
- Checkout with address and payment method
- Order processing with generated order ID
- Bill generation after order confirmation
- Order status screen for customers
- Admin food item add/update/delete/search
- Admin order viewing, search by ID, and status update
- Admin customer list view

## Required Database Tables

The SQL script creates:

- `users`
- `food_items`
- `cart`
- `orders`
- `order_items`

## Notes

This project stores passwords as plain text only to keep the academic JDBC example simple. A production system should hash passwords and add stronger authentication controls.
