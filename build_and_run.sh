#!/bin/bash
# Build Script for Smart Parking Management System with MySQL

echo "Compiling Smart Parking Management System..."
echo ""

# Create directories if they don't exist
mkdir -p bin lib

# Check if MySQL JDBC driver exists
if [ ! -f "lib/mysql-connector-java-8.0.33.jar" ]; then
    echo "ERROR: MySQL JDBC Driver not found in lib folder!"
    echo ""
    echo "Download mysql-connector-java-8.0.33.jar from:"
    echo "https://dev.mysql.com/downloads/connector/j/"
    echo ""
    exit 1
fi

echo "Compiling with MySQL JDBC driver..."
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/com/parking/main/*.java src/com/parking/ui/*.java src/com/parking/models/*.java src/com/parking/services/*.java src/com/parking/util/*.java

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Compilation successful!"
echo ""
echo "Starting Smart Parking Management System..."
echo ""

# Run the application
java -cp "bin:lib/mysql-connector-java-8.0.33.jar" com.parking.main.MainApp
