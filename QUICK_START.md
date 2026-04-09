# Quick Start Guide - Smart Parking Management System

## Prerequisites Checklist

✅ **MySQL Server installed and running**
- [x] You mentioned MySQL is installed on your system
- If MySQL is not running, start it from Services or Command Prompt

## Step 1: Download MySQL JDBC Driver

1. **Download** mysql-connector-java-8.0.33.jar from:
   - Official link: https://dev.mysql.com/downloads/connector/j/
   - Platform Independent version (choose ZIP download)

2. **Extract the JAR file** and locate: `mysql-connector-java-8.0.33.jar`

3. **Create lib folder** in your project:
   ```
   SmartParkingSystem/
   ├── src/
   ├── bin/
   ├── lib/                    <-- Create this folder
   ├── database_schema.sql
   └── build_and_run.bat
   ```

4. **Copy the JAR** to the `lib` folder

## Step 2: Setup MySQL Database

### 2.1 Start MySQL Server

**On Windows (Command Prompt as Administrator):**
```bash
net start MySQL80
```

**Check if MySQL is running:**
```bash
mysql --version
```

### 2.2 Create Database and Tables

1. **Open Command Prompt** in your project folder

2. **Run the SQL script:**
   ```bash
   mysql -u root -p < database_schema.sql
   ```

3. **When prompted for password:**
   - If MySQL has NO password → just press **Enter**
   - If MySQL has a password → enter your password

4. **Verify setup:**
   ```bash
   mysql -u root -p
   ```
   Then in MySQL prompt:
   ```sql
   USE parking_system;
   SHOW TABLES;
   SELECT COUNT(*) FROM users;
   SELECT COUNT(*) FROM cities;
   SELECT COUNT(*) FROM parking_slots;
   EXIT;
   ```

## Step 3: Configure Database Connection (If Needed)

If your MySQL has a different:
- **Username** (not "root")
- **Password** (has a password)
- **Port** (not 3306)

Edit: `src/com/parking/util/DatabaseConnection.java`

```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_system";
private static final String USER = "root";              // Change this
private static final String PASSWORD = "";             // Change this
private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
```

Examples:
```java
// If MySQL password is "mypassword"
private static final String PASSWORD = "mypassword";

// If MySQL runs on port 3307
private static final String URL = "jdbc:mysql://localhost:3307/parking_system";

// If username is "admin"
private static final String USER = "admin";
```

## Step 4: Compile and Run

### Option A: Using Batch File (Windows)

Simply **double-click**: `build_and_run.bat`

Or run in Command Prompt:
```bash
build_and_run.bat
```

### Option B: Using Shell Script (Linux/macOS)

```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

### Option C: Manual Compilation

```bash
javac -cp "lib\mysql-connector-java-8.0.33.jar" -d bin src\com\parking\main\*.java src\com\parking\ui\*.java src\com\parking\models\*.java src\com\parking\services\*.java src\com\parking\util\*.java

java -cp "bin;lib\mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
```

## Step 5: Test the Application

### Login Screen
You should see the login window. Use these test credentials:

**Admin Account:**
- Username: `admin`
- Password: `admin123`

**User Accounts:**
- Username: `user1` | Password: `user123`
- Username: `user2` | Password: `password`

### Application Flow
1. **Login** with one of the test credentials
2. **Select City** - Choose from New York, Los Angeles, or Chicago
3. **View Slots** - See available (green) and occupied (red) slots
4. **Book Slot** - Click a green slot to book, enter vehicle number and hours
5. **Confirm** - Pay the parking fee and complete booking

## Troubleshooting

### Error: "MySQL JDBC Driver not found"
**Solution:** 
- Make sure `mysql-connector-java-8.0.33.jar` is in the `lib` folder
- Check folder name is exactly `lib`

### Error: "Failed to connect to MySQL Database"
**Possible causes:**
1. MySQL server is NOT running
   - **Solution:** Start MySQL: `net start MySQL80`

2. Database doesn't exist
   - **Solution:** Run: `mysql -u root -p < database_schema.sql`

3. Wrong credentials in DatabaseConnection.java
   - **Solution:** Check username and password

4. Wrong port number
   - **Solution:** Verify MySQL runs on port 3306 (not 3307 or other)

### Error: "Access denied for user 'root'"
**Causes:**
- Wrong password
- MySQL has a password but code doesn't include it

**Solution:**
If your MySQL has password "mypass":
```java
private static final String PASSWORD = "mypass";
```

If you forgot your MySQL root password:
```bash
mysqld --skip-grant-tables
mysql -u root
FLUSH PRIVILEGES;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'newpassword';
EXIT;
```

### Can't compile: "package com.mysql.cj.jdbc does not exist"
**Solution:**
- MySQL driver not in classpath during compilation
- Make sure compile command includes: `-cp "lib\\mysql-connector-java-8.0.33.jar"`

## Project Structure

```
SmartParkingSystem/
├── src/
│   └── com/parking/
│       ├── main/
│       │   └── MainApp.java
│       ├── ui/
│       │   ├── LoginFrame.java
│       │   ├── CitySelectionFrame.java
│       │   └── ParkingGridFrame.java
│       ├── models/
│       │   ├── User.java
│       │   ├── City.java
│       │   ├── Slot.java
│       │   └── Booking.java
│       ├── services/
│       │   ├── AuthService.java
│       │   └── ParkingService.java
│       └── util/
│           └── DatabaseConnection.java
├── lib/
│   └── mysql-connector-java-8.0.33.jar
├── bin/                         (auto-generated after compilation)
├── build_and_run.bat           (run this to compile and execute)
├── build_and_run.sh
├── database_schema.sql
├── QUICK_START.md              (this file)
├── MYSQL_SETUP.md              (detailed setup)
└── README.md
```

## Features Available

✅ **User Authentication** - Login for admin and users  
✅ **Multi-City Support** - Select from 3 cities  
✅ **Real-time Slot Status** - View available/occupied slots  
✅ **Slot Booking** - Book slots with vehicle number  
✅ **Fee Calculation** - Automatic fee based on hours  
✅ **MySQL Database** - Persistent data storage  
✅ **Color-coded UI** - Green (available), Red (occupied)  

## Next Steps

1. ✅ Download MySQL JDBC JAR
2. ✅ Setup database using SQL script
3. ✅ Run build_and_run.bat
4. ✅ Login with test credentials
5. ✅ Test all features

## Support

If you encounter issues:
1. Check the **Troubleshooting** section above
2. Verify MySQL is running: `mysql -u root -p -e "SELECT VERSION();"`
3. Check database exists: `mysql -u root -p -e "USE parking_system; SHOW TABLES;"`
4. Review database_schema.sql for correct setup

---

**Good luck with your Smart Parking Management System!**
