package io.github.pusnejc.workouttracker.sessions.api;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JacksonConfig implements ObjectMapperCustomizer {

    @Override
    public void customize(ObjectMapper objectMapper) {
        // Fail on null values in JSON fields (applies globally to all fields)
        // Throws an InvalidNullException, which is a subclass of MismatchedInputException,
        // and is thus handled by MismatchedInputMapper.
        //
        // Without this, we cannot distinguish between a missing field and a field that is
        // explicitly set to null in the JSON payload. PATCH relies on this to keep omitted
        // fields unchanged.
        objectMapper.setDefaultSetterInfo(JsonSetter.Value.forValueNulls(Nulls.FAIL));
    }

}
