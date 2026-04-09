# MySQL Setup Guide for Smart Parking Management System

## Step 1: Install MySQL Server

### Windows
1. Download MySQL from: https://dev.mysql.com/downloads/mysql/
2. Run the installer and follow the setup wizard
3. Default port: 3306
4. Create root password during installation
5. Start MySQL Service (Command Prompt as Admin):
   ```bash
   net start MySQL80
   ```

### macOS
```bash
brew install mysql
brew services start mysql
```

### Linux (Ubuntu/Debian)
```bash
sudo apt-get update
sudo apt-get install mysql-server
sudo mysql_secure_installation
sudo service mysql start
```

## Step 2: Create Database and Tables

1. Open Command Prompt/Terminal and connect to MySQL:
   ```bash
   mysql -u root -p
   ```
   (Enter your root password when prompted)

2. Run the SQL script to create database and tables. Copy and paste the entire content from `database_schema.sql` file:
   ```bash
   mysql -u root -p < database_schema.sql
   ```

   OR manually execute:
   ```sql
   CREATE DATABASE IF NOT EXISTS parking_system;
   USE parking_system;

   CREATE TABLE users (
       id INT PRIMARY KEY AUTO_INCREMENT,
       username VARCHAR(50) UNIQUE NOT NULL,
       password VARCHAR(100) NOT NULL,
       role VARCHAR(20) NOT NULL,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
   );

   CREATE TABLE cities (
       city_id VARCHAR(20) PRIMARY KEY,
       city_name VARCHAR(100) NOT NULL UNIQUE,
       hourly_rate DECIMAL(10, 2) NOT NULL,
       total_slots INT NOT NULL
   );

   CREATE TABLE parking_slots (
       slot_id VARCHAR(50) PRIMARY KEY,
       city_id VARCHAR(20) NOT NULL,
       is_occupied BOOLEAN DEFAULT FALSE,
       vehicle_number VARCHAR(50),
       FOREIGN KEY (city_id) REFERENCES cities(city_id)
   );

   CREATE TABLE bookings (
       booking_id VARCHAR(50) PRIMARY KEY,
       slot_id VARCHAR(50) NOT NULL,
       city_id VARCHAR(20) NOT NULL,
       vehicle_number VARCHAR(50) NOT NULL,
       hours INT NOT NULL,
       total_fee DECIMAL(10, 2) NOT NULL,
       booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id),
       FOREIGN KEY (city_id) REFERENCES cities(city_id)
   );
   ```

3. Insert sample data:
   ```sql
   USE parking_system;

   -- Insert sample users
   INSERT INTO users (username, password, role) VALUES
   ('admin', 'admin123', 'admin'),
   ('user1', 'user123', 'user'),
   ('user2', 'password', 'user');

   -- Insert sample cities
   INSERT INTO cities (city_id, city_name, hourly_rate, total_slots) VALUES
   ('C001', 'New York', 5.0, 20),
   ('C002', 'Los Angeles', 4.0, 25),
   ('C003', 'Chicago', 3.5, 15);

   -- Insert sample parking slots
   INSERT INTO parking_slots (slot_id, city_id, is_occupied, vehicle_number) VALUES
   ('C001-1', 'C001', FALSE, NULL),
   ('C001-2', 'C001', FALSE, NULL),
   ('C001-3', 'C001', TRUE, 'ABC123'),
   ('C001-4', 'C001', FALSE, NULL),
   ('C001-5', 'C001', FALSE, NULL),
   ('C002-1', 'C002', FALSE, NULL),
   ('C002-2', 'C002', FALSE, NULL),
   ('C003-1', 'C003', TRUE, 'XYZ789'),
   ('C003-2', 'C003', FALSE, NULL);
   ```

## Step 3: Download MySQL JDBC Driver

1. Download from: https://dev.mysql.com/downloads/connector/j/
2. Or use this direct link: https://dev.mysql.com/get/Downloads/Connector-J/mysql-connector-java-8.0.33.jar

3. Create a `lib` folder in your project:
   ```bash
   mkdir lib
   ```

4. Place the JAR file in the `lib` folder

## Step 4: Update Compilation & Execution Commands

### Compile (Windows):
```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/com/parking/main/*.java src/com/parking/ui/*.java src/com/parking/models/*.java src/com/parking/services/*.java src/com/parking/util/*.java
```

### Run (Windows):
```bash
java -cp "bin;lib/mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
```

### Compile (Linux/macOS):
```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/com/parking/main/*.java src/com/parking/ui/*.java src/com/parking/models/*.java src/com/parking/services/*.java src/com/parking/util/*.java
```

### Run (Linux/macOS):
```bash
java -cp "bin:lib/mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
```

## Step 5: Update Database Configuration (Optional)

If your MySQL is configured differently, edit the database connection parameters in `DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_system";
private static final String USER = "root";
private static final String PASSWORD = "your_password"; // Change to your MySQL password
private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
```

## Verification

1. Verify MySQL is running:
   ```bash
   mysql -u root -p -e "SELECT VERSION();"
   ```

2. Verify database exists:
   ```bash
   mysql -u root -p -e "USE parking_system; SHOW TABLES;"
   ```

3. Run the application:
   ```bash
   java -cp "bin;lib/mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
   ```

Login with test credentials:
- **Username**: admin | **Password**: admin123
- **Username**: user1 | **Password**: user123

## Troubleshooting

### Connection Refused Error
- Ensure MySQL server is running
- Check if port 3306 is correct in connection string
- Verify firewall isn't blocking MySQL

### "No suitable driver found"
- Ensure mysql-connector-java JAR is in lib folder
- Check classpath includes the JAR file
- Verify JAR filename matches in classpath

### Access Denied Error
- Verify username (default: root) is correct
- Verify password matches your MySQL configuration
- Check database user has proper permissions

## Notes

- The application will create all necessary tables on first run if you use the provided schema
- All sample data is pre-loaded in the database
- Data persists after application restart
- To reset data, run the SQL INSERT statements again
