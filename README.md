# Library Management API

A Spring Boot placement sample for managing a library catalog and member records. It uses Spring MVC, Spring Data JPA, and MySQL.

## Prerequisites

- Windows PowerShell 5.1 and JDK 17. Set `JAVA_HOME` to your JDK installation.
- A MySQL 8 database for running the application. To run the tests, have the MySQL Community Server 8.x Windows binaries (`mysqld.exe` and `mysql.exe`).
- Access to Maven Central for the first build. The wrapper downloads the pinned Maven distribution and checks its checksum.

Run from the repository root. Replace the example JDK path with your installation path.

```powershell
$env:JAVA_HOME = 'C:\Java\jdk-17'
& "$env:JAVA_HOME\bin\java.exe" -version
.\mvnw.cmd --version
```

## Run locally

Create an empty MySQL database and give a dedicated application account access to that database. Hibernate uses `ddl-auto=update`, so the account needs permissions to create and update tables as well as read and write records.

Set the three Spring Boot datasource environment variables in the shell that starts the app. Replace the sample database and username with yours. The password prompt keeps the value out of command history, and the example clears the password variable when the app exits. A `.env` file requires a separate loader to export variables into the process environment.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:3306/library'
$env:SPRING_DATASOURCE_USERNAME = 'library_app'
$secret = Read-Host 'MySQL application password' -AsSecureString
try {
    $env:SPRING_DATASOURCE_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
    .\mvnw.cmd spring-boot:run
} finally {
    Remove-Item Env:SPRING_DATASOURCE_PASSWORD -ErrorAction SilentlyContinue
    $secret.Dispose()
}
```

In a second PowerShell window, list books. An empty catalog returns an empty JSON array.

```powershell
Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8080/api/books' |
    Select-Object -ExpandProperty Content
```

## Verify with MySQL

Use the path to your MySQL installation's `bin` directory. The helper starts a separate MySQL process on a loopback port, generates temporary credentials, and checks the server's data directory and empty schema before invoking `mvnw.cmd clean verify`. The test context uses its own datasource and creates its tables. MockMvc requests populate the database with synthetic records. The helper stops the test server and removes its data directory when it exits.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify-mysql.ps1 -MySqlBin 'C:\Program Files\MySQL\MySQL Server 8.0\bin'
Get-Content .\target\surefire-reports\com.examly.springapp.SpringappApplicationTests.txt
```

The execution-policy option applies to this child PowerShell process. To package the application without running the integration suite, use `.\mvnw.cmd -DskipTests package`.

## API scope

| API | Implemented operations |
| --- | --- |
| `/api/books` | Create, list, retrieve by ID, update, and filter by title or category name |
| `/api/book-categories` | Create, list, retrieve by ID, update, delete, and paginate at `/page/{page}/{size}` |
| `/api/members` | Create, list, retrieve by ID, update, and look up by phone or email |
| `GET /api/borrows/{id}` | Returns the placeholder text `Borrow {id}` without accessing a borrow record |
| `/api/fines` | The controller declares this base path and maps no HTTP operations |
