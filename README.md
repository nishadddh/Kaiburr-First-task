# Task Manager (Java, Spring Boot, MongoDB)

Minimal implementation of Task REST API requested.

## Features implemented
- Java Spring Boot application exposing REST endpoints to:
  - GET `/api/tasks` - list all tasks or by `?id=...`
  - PUT `/api/tasks` - create/update a task (validates command for safety)
  - DELETE `/api/tasks?id=...` - delete task
  - GET `/api/tasks/find?q=...` - find tasks by name substring
  - PUT `/api/tasks/{id}/run` - run the command for given task and record execution

- Tasks stored in MongoDB (configured at `mongodb://localhost:27017/taskdb`).
- Simple command safety: only allows letters, numbers, spaces, `. / - _`

## How to run (local)
1. Install Java 17 and Maven.
2. Start MongoDB locally (or use Docker):
   ```bash
   docker run -d -p 27017:27017 --name task-mongo mongo:6.0
   ```
3. Build and run:
   ```bash
   mvn -v
   mvn package
   mvn spring-boot:run
   ```
   Application runs on port 8080.

## Example usage (curl)

Create/PUT a task:
```bash
curl -X PUT http://localhost:8080/api/tasks -H "Content-Type: application/json" -d '{
  "id":"t1",
  "name":"Print Hello",
  "owner":"Nishad",
  "command":"echo Hello World"
}'
```

List all tasks:
```bash
curl http://localhost:8080/api/tasks
```

Get by id:
```bash
curl "http://localhost:8080/api/tasks?id=t1"
```

Run task:
```bash
curl -X PUT http://localhost:8080/api/tasks/t1/run
```

Find by name:
```bash
curl "http://localhost:8080/api/tasks/find?q=Print"
```

Delete:
```bash
curl -X DELETE "http://localhost:8080/api/tasks?id=t1"
```

## Notes and limitations
- This implementation executes shell commands on the host where the Java app runs. In the original requirement, commands should run in a Kubernetes pod; adapting to kubernetes (creating pods and running commands) requires Kubernetes client and additional code. This minimal implementation runs commands locally and records output.
- The command validator is intentionally conservative; extend `SAFE_CMD` if you need more flexibility.
- Make sure MongoDB is reachable at the configured URI.

## Repository contents
- `pom.xml` - Maven build
- `src/main/java/...` - source code
- `src/main/resources/application.properties` - config
- `docker-compose.yml` - optional to run MongoDB locally
- `README.md` - this file

