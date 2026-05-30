# Student Record Management System

A desktop CRUD application built with JavaFX, JDBC, and PostgreSQL. Allows users to add, update, delete, and view student records through a simple GUI.

## Features
- Add, update, and delete student records
- Input validation with warning dialogs
- Dropdown selection for year level
- Click-to-edit via table row selection

## Tech Stack
- Java
- JavaFX
- PostgreSQL
- JDBC (postgresql-42.7.x)

## Setup
1. Create a PostgreSQL database named `studentdb`
2. Run the following SQL to create the table:
```sql
   CREATE TABLE students (
       id SERIAL PRIMARY KEY,
       name VARCHAR(100) NOT NULL,
       course VARCHAR(100) NOT NULL,
       year_level VARCHAR(20) NOT NULL
   );
```
3. Copy `config.properties.example` to `config.properties` and fill in your database credentials
4. Add the PostgreSQL JDBC driver `.jar` to your project classpath
5. Run `MainApp.java`
