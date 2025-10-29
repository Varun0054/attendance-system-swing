# College Attendance System (Java Swing + MySQL)

A minimal college attendance desktop app (students + daily attendance) using Java Swing and MySQL.

## Features
- Student management (Roll No, Name, Course, Semester)
- Mark attendance (date, status, optional in/out)
- Simple reports (by student and date range)
- Configurable DB via `src/main/resources/config.properties`

## Prerequisites
- JDK 11+
- Maven 3.8+
- MySQL 8+

## Setup
1. Configure database:
   - Create database (default: `attendance_db`)
   - Edit `src/main/resources/config.properties` with your MySQL credentials
   - Run `schema.sql` in your MySQL client

2. Build and run:
```bash
mvn clean package
mvn exec:java -Dexec.mainClass="com.attendance.App"
```

Or run the jar:
```bash
mvn -q -DskipTests package
java -jar target/attendance-system-1.0.0.jar
```

## Add students (manual)
Use the "Students" tab in the app to add students manually with Roll No, Name, Course, and Semester.

## Notes on attendance
- Status options: PRESENT, ABSENT, LEAVE
- If you click Save with status PRESENT:
  - No times entered: Check-In auto-fills current time
  - Only Check-In provided: Check-Out auto-fills current time

## Database Configuration
`src/main/resources/config.properties` example:
```
db.url=jdbc:mysql://localhost:3306/attendance_db?useSSL=false&serverTimezone=UTC
db.user=root
db.password=your_password
```

## Default Admin
- username: `admin`
- password: `admin123` (demo only)

## Notes
- Demo app: no hashing, no roles beyond admin
- Uses core Swing only
