# Workout Tracker: Workout Sessions

Workout Tracker helps lifters log their strength training and review past workouts.

The Workout Sessions service lets a lifter start a workout, add exercises from the catalogue, and record sets as they train. They can also review completed workouts in their history.

## Planned MVP

- Start an empty workout and add exercises from the catalogue.
- Record sets with repetitions and weight.
- Finish a workout and review it in history.

## Build, run, and test

Requires Java 25. Maven is provided through the wrapper.

Build and run all tests:

```powershell
.\mvnw.cmd clean verify
```

Start the local PostgreSQL database on `localhost:5433` (requires Docker):

```powershell
docker compose -f deployment/docker-compose.yaml up -d
```

When the service starts, Liquibase creates the schema if it doesn't exist yet. To stop the database, run `docker compose -f deployment/docker-compose.yaml down` (add `-v` to also delete its data).

Run in development mode (the API is served at `http://localhost:8081/v1`):

```powershell
.\mvnw.cmd quarkus:dev
```

Adding exercises to a session looks them up in the [Exercise Catalogue](https://github.com/workout-tracker-project/exercise-catalogue), which must be running on `http://localhost:8080`.

Run the unit tests (they mock storage and the Exercise Catalogue, so they need neither the database nor the catalogue):

```powershell
.\mvnw.cmd test
```

GitHub Actions builds the project and runs the tests on every pull request. A pull request can only be merged into `main` when they pass.

## Run in Docker

You don't need Java or Maven installed; Docker builds and runs everything. Run the commands from the project root.

Start the database:

```powershell
docker compose -f deployment/docker-compose.yaml up -d --wait
```

Build the image (Maven runs inside the build stage, tests are skipped because CI runs them):

```powershell
docker build -f deployment/Dockerfile -t workout-sessions .
```

Or pull the published image instead:

```powershell
docker pull pusnejc/workout-sessions:latest
```

Run it in the database's network (use `pusnejc/workout-sessions:latest` as the last argument for the pulled image):

```powershell
docker run --rm --name workout-sessions -p 8081:8081 --network workout-sessions_default --add-host=host.docker.internal:host-gateway -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://postgres:5432/workout_sessions -e QUARKUS_REST_CLIENT_CATALOGUE_URL=http://host.docker.internal:8080/v1 workout-sessions
```

The API is then served at `http://localhost:8081/v1`. `--network workout-sessions_default` joins the network Docker Compose created for the database, where the database is reachable as `postgres` on its internal port `5432`; inside a container, `localhost` would be the container itself. `host.docker.internal` is the name for your computer: Docker Desktop provides it automatically, and `--add-host` adds it on Linux, so the service reaches the Exercise Catalogue wherever it is published on port 8080, either in development mode or as its own container (see its [README](https://github.com/workout-tracker-project/exercise-catalogue#run-in-docker)). Any other setting from `application.properties` can be overridden the same way with an environment variable. Stop the container with `Ctrl+C`.

## Ownership

Maintained by [pusnejc](https://github.com/pusnejc).

## Related links

- [Project documentation](https://github.com/workout-tracker-project/exercise-catalogue/tree/main/docs)
- [Exercise Catalogue repository](https://github.com/workout-tracker-project/exercise-catalogue)
