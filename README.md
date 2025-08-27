# Spring AOP Demo

This project is a hands-on demonstration of Aspect-Oriented Programming (AOP) with the Spring Framework. It showcases two primary approaches for implementing AOP:
1.  **Annotation-Based Aspects:** Using custom annotations to mark methods that should be advised.
2.  **Pointcut-Based Aspects:** Using pointcut expressions to advise methods based on their location in the codebase.

The project implements a simple User CRUD service and uses AOP to add auditing to the service layer.

## Getting Started

### Prerequisites
*   Java 17+
*   Maven 3.2+
*   Docker and Docker Compose

### How to Run
1.  **Start the PostgreSQL database:**
    ```bash
    docker-compose up -d
    ```
2.  **Create the database:**
    ```bash
    docker exec -it postgres-spring-aop psql -U postgres -c "CREATE DATABASE user_db;"
    ```
3.  **Run the Spring Boot application:**
    ```bash
    mvn spring-boot:run
    ```
    The application will be running at `http://localhost:8090`.

### API Endpoints

*   `POST /api/users/create`: Creates a new user.
*   `GET /api/users`: Retrieves all users.
*   `GET /api/users/{id}`: Retrieves a user by their ID.
*   `PUT /api/users/{id}`: Updates a user.
*   `DELETE /api/users/{id}`: Deletes a user.

## AOP Implementations

This project contains two aspects in the `src/main/java/com/rmowlana/springaop/aspect` package:

1.  **`AuditAspectWithAnnotation.java`:** This aspect uses the `@AuditLog` annotation to advise methods. Any method annotated with `@AuditLog` will be intercepted, and an audit event will be logged.
2.  **`AuditAspectWithPointcut.java`:** This aspect uses a pointcut expression to advise all methods in the `com.rmowlana.springaop.service` package. It automatically logs an audit event for any method executed in the service layer.

### Important Note on Double Logging

By default, both aspects are active. This means that when you make a request to any of the user endpoints, the action will be logged **twice**:
*   Once by `AuditAspectWithAnnotation` (because the controller methods are annotated with `@AuditLog`).
*   Once by `AuditAspectWithPointcut` (because the controller methods call service methods, which are advised by the pointcut).

This is intentional to demonstrate both AOP approaches working simultaneously. If you want to disable one of the aspects, you can comment out the `@Component` annotation on either `AuditAspectWithAnnotation.java` or `AuditAspectWithPointcut.java`.