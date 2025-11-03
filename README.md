# 🏦 Java Banking Management System (with PostgreSQL)

A simple **Bank Management System** built using **Java** and **PostgreSQL**.  
It demonstrates the use of **OOP concepts**, **JDBC (database connectivity)**, and basic CRUD operations.

---

## 🚀 Features

- User login, registration, deposit, withdraw, and balance check  
- Admin login to view and manage users  
- Data stored securely in PostgreSQL database  

---

## 🧰 Requirements

- Java JDK 8 or later  
- PostgreSQL (v14 or later)  
- PostgreSQL JDBC Driver (`postgresql-42.7.3.jar`)

---

## ⚙️ Setup Instructions

### 1️⃣ Create Database in PostgreSQL

```sql
CREATE DATABASE bankdb;
\c bankdb;

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    balance DECIMAL(10,2) DEFAULT 0.00
);

CREATE TABLE admin (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

INSERT INTO admin (username, password) VALUES ('admin', 'admin123');
