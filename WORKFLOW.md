# Workflow Logic

## Lifecycle

1. A logged-in user creates a task or booking from the form or the `POST /tasks` REST endpoint.
2. The backend sets the new record to `PENDING` automatically.
3. A notification simulation is written to the application log.
4. A manager or admin reviews the request from the dashboard or the `PUT /tasks/{id}/approve` endpoint.
5. The task moves to either `APPROVED` or `REJECTED`.
6. A second notification simulation is written to the log with the final decision.

## Role Rules

- Any authenticated user can view the dashboard and create new tasks.
- Only `MANAGER` and `ADMIN` roles can approve or reject tasks.
- Role enforcement is applied both in Spring Security route rules and method-level authorization.

## UI Flow

- `/login` provides a basic authentication screen.
- `/` shows summary cards, filter/sort controls, review actions, and the calendar-style schedule.
- `/tasks/new` exposes the task creation form.
- `/tasks/export` downloads all tasks as CSV.

## Sorting and Filtering

- Filtering is done by `TaskStatus` (`PENDING`, `APPROVED`, `REJECTED`).
- Sorting supports `date` and `priority`.
- The dashboard list and the REST `GET /tasks` endpoint use the same service logic.

## Notification Simulation

Notification behavior is intentionally simple for the assignment:

- On create: a log entry records the task title and assigned user.
- On review: a log entry records the task title and approved/rejected status.

This keeps the workflow observable without requiring SMTP configuration.
