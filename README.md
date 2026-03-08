	# Hibernate Criteria Query Project
## Project Overview
A Maven-based Hibernate application demonstrating HCQL (Hibernate Criteria Query Language) to query MySQL database.
## Requirements
-	JDK 17
-	Eclipse 2023
-	MySQL 8.0+
-	Maven 3.8+
## Database Setup
1.	Create database: `show_prk`
2.	Create table: `users`
```sql
CREATE DATABASE show_prk;
USE show_prk;
CREATE TABLE users ( rollno INT PRIMARY KEY,
name VARCHAR(50)
);
