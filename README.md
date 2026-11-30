# Library Management API

A Java and Spring Boot backend built for a semester project. It uses Spring MVC controllers, service classes, and Spring Data JPA repositories to manage a library catalog and member records.

## Implemented scope

| API | Operations in this snapshot |
| --- | --- |
| `/api/books` | Create, list, retrieve, update, and search by title or category |
| `/api/book-categories` | Create, list, retrieve, update, delete, and paginate |
| `/api/members` | Create, list, retrieve, update, and look up by phone or email |
| `/api/borrows`, `/api/fines` | Data models and repositories are present. The borrow route returns placeholder text, and the fine controller has no operations. |

## Run locally

Use JDK 17, Maven, and a disposable local MySQL database. Create the database and set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for the local process. The application configuration uses Hibernate schema updates.

```sh
mvn spring-boot:run
```

Open `http://localhost:8080/api/books`. To run the included Spring/MockMvc tests against your development database, use `mvn test`.

**Status** · Semester project. The repository includes an earlier Surefire report with 80 tests passing. A clean current run remains to be verified.
