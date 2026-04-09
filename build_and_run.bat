@echo off
REM Build Script for Smart Parking Management System with MySQL

echo Compiling Smart Parking Management System...
echo.

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin
if not exist "lib" mkdir lib

REM Check if MySQL JDBC driver exists
if not exist "lib\mysql-connector-java-8.0.33.jar" (
    echo ERROR: MySQL JDBC Driver not found in lib folder!
    echo.
    echo Download mysql-connector-java-8.0.33.jar from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo.
    pause
    exit /b 1
)

echo Compiling with MySQL JDBC driver...
javac -cp "lib\mysql-connector-java-8.0.33.jar" -d bin src\com\parking\main\*.java src\com\parking\ui\*.java src\com\parking\models\*.java src\com\parking\services\*.java src\com\parking\util\*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Starting Smart Parking Management System...
echo.

java -cp "bin;lib\mysql-connector-java-8.0.33.jar" com.parking.main.MainApp

pause
