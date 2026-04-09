# Smart Parking Management System (Desktop)

A Java Swing-based desktop application for managing vehicle parking slots across multiple cities. Users can login, select cities, view available parking slots, and book slots based on hourly parking rates.

## Features

- **User Authentication**: Login for both Admin and Regular Users
- **Multi-City Support**: Select from multiple cities with different hourly rates
- **Real-time Slot Status**: View available and occupied parking slots
- **Slot Booking**: Book available slots by entering vehicle number and parking duration
- **Fee Calculation**: Automatic calculation of parking fees based on hourly rate and duration
- **MySQL Database**: Persistent data storage with JDBC connectivity
- **Responsive UI**: User-friendly Swing-based GUI with color-coded slots

## Project Structure

```
src/
├── com/parking/
│   ├── main/
│   │   └── MainApp.java              (Entry point)
│   ├── ui/
│   │   ├── LoginFrame.java           (Login page)
│   │   ├── CitySelectionFrame.java   (City dropdown)
│   │   └── ParkingGridFrame.java     (Parking slots grid)
│   ├── models/
│   │   ├── User.java                 (User data object)
│   │   ├── City.java                 (City data object)
│   │   ├── Slot.java                 (Parking slot data object)
│   │   └── Booking.java              (Booking record)
│   ├── services/
│   │   ├── AuthService.java          (Authentication logic)
│   │   └── ParkingService.java       (Parking business logic)
│   └── util/
│       └── DatabaseConnection.java   (MySQL JDBC connection)
```

## Quick Start

### 1. Download MySQL JDBC Driver
- Download `mysql-connector-java-8.0.33.jar` from https://dev.mysql.com/downloads/connector/j/
- Create a `lib` folder in the project
- Place the JAR file in the `lib` folder

### 2. Setup MySQL Database
```bash
mysql -u root -p < database_schema.sql
```
(If no password, just press Enter when prompted)

### 3. Compile and Run
**Windows:**
```bash
build_and_run.bat
```

**Linux/macOS:**
```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

**Manual:**
```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/com/parking/main/*.java src/com/parking/ui/*.java src/com/parking/models/*.java src/com/parking/services/*.java src/com/parking/util/*.java

java -cp "bin:lib/mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
```

## Test Credentials

### Admin Account
- **Username**: admin
- **Password**: admin123

### User Accounts
- **Username**: user1 | **Password**: user123
- **Username**: user2 | **Password**: password

## Sample Data

### Cities (Pre-loaded in Database)
1. **New York** - Rs. 5.0/hour - 20 slots
2. **Los Angeles** - Rs. 4.0/hour - 25 slots
3. **Chicago** - Rs. 3.5/hour - 15 slots

## Database Schema

The application uses the following tables:

- **users**: Stores user credentials and roles
- **cities**: Stores city information and hourly rates
- **parking_slots**: Stores slot status and vehicle information
- **bookings**: Stores booking history and fee records

See `database_schema.sql` for complete schema.

## Application Flow

1. **Login Page**: Enter credentials and login
2. **City Selection**: Choose a city to view parking slots
3. **Parking Grid**: 
   - **Green slots** = Available (click to book)
   - **Red slots** = Occupied
4. **Booking Dialog**: Enter vehicle number and parking hours to complete booking

## Color Scheme

- **Green**: Available parking slots
- **Red**: Occupied parking slots
- **Blue**: Header and confirm buttons
- **Light Gray**: Background

## Configuration

To connect to a different MySQL instance, edit `src/com/parking/util/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_system";
private static final String USER = "root";
private static final String PASSWORD = ""; // Enter password if needed
```

## Requirements

- **Java**: JDK 8 or higher
- **MySQL**: Version 5.7 or higher
- **MySQL JDBC Driver**: mysql-connector-java-8.0.33.jar

## Documentation

- `QUICK_START.md` - Step-by-step setup guide
- `MYSQL_SETUP.md` - Detailed MySQL configuration
- `database_schema.sql` - Database schema and sample data

## Troubleshooting

### Connection Refused
- Ensure MySQL server is running
- Check if port 3306 is correct

### "No suitable driver found"
- Verify mysql-connector-java JAR is in lib folder
- Ensure jar filename matches in classpath

### Access Denied
- Verify username and password
- Check database user has proper permissions

For more troubleshooting, see `QUICK_START.md`

## Technologies Used

- **Java 8+** - Programming language
- **Swing** - GUI Framework
- **MySQL** - Relational database
- **JDBC** - Database connectivity

## Future Enhancements

- Admin dashboard for viewing all bookings
- Payment gateway integration
- Report generation
- Email notifications for bookings
- Mobile application version
- Advanced search and filtering

## Notes

- All data persists in MySQL database
- Application requires active MySQL connection
- Test data is pre-loaded in database_schema.sql
- The application uses a singleton pattern for DatabaseConnection

## License

This is a course-based project.

## Author

Smart Parking Management System - Course Project

