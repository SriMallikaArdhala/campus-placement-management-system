## Campus Placement Management System (CPMS)
A console-based Campus Placement Management System developed using
Core Java, JDBC, and MySQL. The application supports student
registration, job management, placement applications, application-status
updates, and placement reports.
# Features
# Student
- Register a student with name, department, six semester percentages,
  and skills.
- View the student's profile, semester marks, calculated average, and
  skills.
- View available jobs.
- Apply for eligible jobs.
- View the student's own applications and their statuses.
# Admin
- View registered students.
- Add and view job openings.
- View all placement applications.
- Update an application's status from PENDING to SELECTED or
  REJECTED.
- View placement summary reports.
# Validation and data handling
- Semester marks must be between 0 and 100.
- Registration requires six semester marks.
- Skills are trimmed, converted to uppercase, and duplicate skills are
  removed.
- A student's average is calculated from the six semester marks.
- A student can apply only when their average meets the job's minimum
  percentage.
- Duplicate applications for the same student and job are prevented.
- Only PENDING applications can be updated to a final status.
- Student registration uses a database transaction so related records
  are saved together or rolled back on failure.
## Technology Stack
- Java 21
- JDBC
- MySQL 8.x
- MySQL Connector/J 26.10.0
- IntelliJ IDEA (development IDE)
## Project Structure
```text
CPMS/
│
├── src/
│   └── com/
│       └── codegnan/
│           └── app/
│               └── cpms/
│                   ├── Main.java
│                   ├── entity/
│                   │   ├── Student.java
│                   │   ├── StudentSemesterMark.java
│                   │   ├── StudentSkill.java
│                   │   ├── Job.java
│                   │   └── JobApplication.java
│                   ├── dao/
│                   │   ├── StudentDAO.java
│                   │   ├── JobDAO.java
│                   │   ├── ApplicationDAO.java
│                   │   └── ReportDAO.java
│                   ├── service/
│                   │   ├── StudentService.java
│                   │   ├── JobService.java
│                   │   ├── ApplicationService.java
│                   │   └── ReportService.java
│                   └── util/
│                       └── DBConnection.java
│
├── database/
│   └── schema.sql
│
└── README.md

database/
└── schema.sql
 ```
The structure above reflects the DAO/service-based implementation.
Adjust the paths if your IntelliJ project uses a different source-root
layout.

## Database Setup
1. Start MySQL Server.
2. Open MySQL Workbench or a MySQL command-line client.
3. Create the database
Configure the Database Connection
Open DBConnection.java and verify the connection URL, database name,
username, and password.

## Example configuration:
String url = "jdbc:mysql://localhost:3306/cpms";
String username = "root";
String password = "YOUR_MYSQL_PASSWORD";
Replace YOUR_MYSQL_PASSWORD with your local MySQL password. Do not
commit real database passwords to a public repository. Prefer
environment variables or a local configuration file excluded from Git.
Add MySQL JDBC Driver
Add MySQL Connector/J 26.10.0 to the project's
dependencies/classpath. If you are using IntelliJ with a manually
downloaded JAR, add it under:

## File → Project Structure → Modules → Dependencies → + → JARs or Directories

If the project uses Maven, configure the corresponding MySQL Connector/J
dependency in pom.xml.
Run the Application
1. Open the project in IntelliJ IDEA.
2. Confirm that Java 21 is configured as the project SDK.
3. Confirm that MySQL is running and the cpms database and tables
   exist.
4. Confirm that the MySQL JDBC driver is available.
5. Run Main.java.
6. Follow the console menu.
Main Menu
The application provides these top-level options:
- 1 --- Register Student
- 2 --- Admin Menu
- 3 --- Student Menu
- 0 --- Exit
The Admin and Student menus provide the operations described in the

## Future Enhancements
- Add authentication and role-based login.
- Build a web interface for students and administrators.
- Expose backend operations through REST APIs.
- Add automated unit and integration tests.
- Deploy the web application and database to suitable hosting
  services.
