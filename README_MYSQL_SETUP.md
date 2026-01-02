# MySQL Database Setup for Hostel Management System

## Database Configuration

The application uses MySQL database with the following credentials:
- **Username:** root
- **Password:** Sanket@2005
- **Database:** hostel_management (created automatically)
- **Host:** localhost:3306

## Setup Instructions

1. **Install MySQL Server** (if not already installed)
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Install and set root password to: Sanket@2005

2. **Install MySQL JDBC Driver**
   - Download mysql-connector-java-8.0.33.jar (or latest version)
   - Place it in the same directory as HostelAllotmentSystem.java
   - Or add it to your classpath

3. **Compile the Application**
   ```
   javac -cp ".;mysql-connector-java-8.0.33.jar" HostelAllotmentSystem.java
   ```

4. **Run the Application**
   ```
   java -cp ".;mysql-connector-java-8.0.33.jar" HostelAllotmentSystem
   ```

## Database Tables

The application automatically creates the following tables:

1. **students** - Stores student login and profile information
2. **parents** - Stores parent login information and student mapping
3. **complaints** - Stores student complaints
4. **attendance** - Stores student attendance records
5. **visitors** - Stores visitor registration information
6. **night_out_requests** - Stores night out requests

## Features

- Automatic database and table creation
- Data persistence across sessions
- Foreign key relationships for data integrity
- Photo storage as BLOB in database

