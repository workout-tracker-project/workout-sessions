package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {
    @Context
    ResourceInfo resourceInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        Set<ConstraintViolation<?>> violations = exception.getConstraintViolations();

        if (violations.stream().anyMatch(this::isQueryParameter)) {
            Response.Status status = Response.Status.BAD_REQUEST;

            List<ProblemErrorsInner> errors = violations.stream()
                    .filter(this::isQueryParameter)
                    .map(violation -> new ProblemErrorsInner()
                            .field(queryParam(violation).value())
                            .message(violation.getMessage()))
                    .toList();

            return Response.status(status)
                    .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                    .entity(new Problem()
                            .type(Problem.TypeEnum.ABOUT_BLANK)
                            .title(status.getReasonPhrase())
                            .status(status.getStatusCode())
                            .detail("One or more query parameters are invalid.")
                            .code("INVALID_QUERY_PARAMETERS")
                            .errors(errors))
                    .build();
        }

        if (violations.stream().anyMatch(this::isMissingBody)) {
            return Response.status(422)
                    .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                    .entity(new Problem()
                            .type(Problem.TypeEnum.ABOUT_BLANK)
                            .title("Unprocessable Content")
                            .status(422)
                            .detail("Request body is required.")
                            .code("VALIDATION_FAILED"))
                    .build();
        }

        List<ProblemErrorsInner> errors = violations.stream()
                .map(violation -> new ProblemErrorsInner()
                        .field(fieldName(violation))
                        .message(violation.getMessage()))
                .toList();

        return Response.status(422)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem()
                        .type(Problem.TypeEnum.ABOUT_BLANK)
                        .title("Unprocessable Content")
                        .status(422)
                        .detail("One or more fields are invalid.")
                        .code("VALIDATION_FAILED")
                        .errors(errors))
                .build();
    }

    private static String fieldName(ConstraintViolation<?> violation) {
        return lastNode(violation).getName();
    }

    private static Path.Node lastNode(ConstraintViolation<?> violation) {
        Path.Node last = null;
        for (Path.Node node : violation.getPropertyPath()) {
            last = node;
        }
        return last;
    }

    private boolean isMissingBody(ConstraintViolation<?> violation) {
        Path.Node last = lastNode(violation);
        return last != null && last.getKind() == ElementKind.PARAMETER && !isQueryParameter(violation);
    }

    private boolean isQueryParameter(ConstraintViolation<?> violation) {
        return queryParam(violation) != null;
    }

    private QueryParam queryParam(ConstraintViolation<?> violation) {
        Path.Node last = lastNode(violation);

        if (last == null || last.getKind() != ElementKind.PARAMETER) {
            return null;
        }

        int index = last.as(Path.ParameterNode.class).getParameterIndex();
        Method method = resourceInfo.getResourceMethod();

        return Stream.concat(Stream.of(method), interfaceDeclarations(method))
                .map(m -> m.getParameters()[index].getAnnotation(QueryParam.class)) // annotation or null
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private static Stream<Method> interfaceDeclarations(Method method) {
        // among the interfaces of the declaring class,
        // find the method with the same name and parameter types (if it exists)
        return Arrays.stream(method.getDeclaringClass().getInterfaces())
                .flatMap(type -> {
                    try {
                        return Stream.of(type.getMethod(method.getName(), method.getParameterTypes()));
                    } catch (NoSuchMethodException e) {
                        return Stream.empty();
                    }
                });
    }
}
