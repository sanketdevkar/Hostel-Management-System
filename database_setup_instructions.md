# Database Setup Instructions

## Quick Setup

### Option 1: Using MySQL Command Line

1. Open MySQL Command Line Client or MySQL Workbench
2. Connect as root user (password: Sanket@2005)
3. Run the schema file:
   ```sql
   source database_schema.sql
   ```
   OR copy and paste the contents of `database_schema.sql` into MySQL

### Option 2: Using MySQL Workbench

1. Open MySQL Workbench
2. Connect to your MySQL server (root/Sanket@2005)
3. Go to File > Open SQL Script
4. Select `database_schema.sql`
5. Click the Execute button (lightning bolt icon)

### Option 3: Command Line (Windows)

```bash
mysql -u root -p < database_schema.sql
```
When prompted, enter password: `Sanket@2005`

### Option 4: Direct SQL Execution

1. Connect to MySQL:
   ```bash
   mysql -u root -p
   ```
2. Enter password: `Sanket@2005`
3. Copy and paste the contents of `database_schema.sql`

## Verify Installation

After running the schema, verify tables were created:

```sql
USE hostel_management;
SHOW TABLES;
```

You should see 6 tables:
- students
- parents
- complaints
- attendance
- visitors
- night_out_requests

## Check Table Structure

To view the structure of any table:

```sql
DESCRIBE students;
DESCRIBE parents;
DESCRIBE complaints;
DESCRIBE attendance;
DESCRIBE visitors;
DESCRIBE night_out_requests;
```

## Database Credentials

- **Host:** localhost
- **Port:** 3306
- **Username:** root
- **Password:** Sanket@2005
- **Database:** hostel_management

## Notes

- The application will automatically create the database and tables if they don't exist
- Running this schema file manually is optional but recommended for production setups
- All tables use InnoDB engine with UTF8MB4 encoding for proper character support
- Foreign key constraints ensure data integrity
- Indexes are created for better query performance


