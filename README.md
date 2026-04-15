# Task Approval App

Task Approval App is a Spring Boot web application for creating, reviewing, and tracking tasks or bookings through a simple approval workflow. It includes form-based UI pages, REST endpoints, role-based access control, CSV export, a lightweight calendar view, and seeded demo users for quick evaluation.

## Stack

- Java 17
- Spring Boot 3
- Spring MVC + Thymeleaf
- Spring Security
- Spring Data JPA
- H2 in-memory database
- JUnit 5 + Mockito

## Features

- Basic login/logout with seeded users
- Dashboard showing pending, approved, and rejected counts
- Form to create tasks/bookings with title, description, date/time, priority, and assigned user
- Task list with filtering by status and sorting by date or priority
- Approval workflow with manager/admin-only approve and reject actions
- Notification simulation through console logging
- Calendar-style upcoming schedule section
- CSV export of all tasks
- REST API matching the assignment paths

## Seeded Accounts

- `admin / admin123`
- `manager / manager123`
- `user / user123`

## Run Locally

1. Ensure Java 17+ and Maven are installed.
2. From the project root, run:

```bash
mvn spring-boot:run
```

3. Open `http://localhost:8080`
4. Optional: open `http://localhost:8080/h2-console`

H2 settings:

- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: leave blank

## REST API

### Create task

`POST /tasks`

```json
{
  "title": "Board meeting booking",
  "description": "Reserve the executive room and set agenda prep.",
  "taskDateTime": "2026-04-20T10:00:00",
  "priority": "HIGH",
  "assignedUserId": 3
}
```

### List tasks

`GET /tasks?status=PENDING&sort=priority`

### Approve or reject task

`PUT /tasks/{id}/approve`

```json
{
  "status": "APPROVED"
}
```

## Security Model

- `USER`: can log in, create tasks, and view the dashboard
- `MANAGER`: can do everything a user can do plus approve/reject tasks
- `ADMIN`: same approval privileges as manager, intended for expanded administration

## Tests

Run:

```bash
mvn test
```

## Deliverables Included

- Source code in this repository
- Setup and run instructions in `README.md`
- Workflow explanation in `WORKFLOW.md`
