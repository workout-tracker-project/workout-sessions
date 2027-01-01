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

## Ownership

Maintained by [pusnejc](https://github.com/pusnejc).

## Related links

- [Project documentation](https://github.com/workout-tracker-project/exercise-catalogue/tree/main/docs)
- [Exercise Catalogue repository](https://github.com/workout-tracker-project/exercise-catalogue)
