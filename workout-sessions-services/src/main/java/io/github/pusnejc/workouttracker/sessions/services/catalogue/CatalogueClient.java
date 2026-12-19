package io.github.pusnejc.workouttracker.sessions.services.catalogue;

import java.util.UUID;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@Path("/exercises")
@RegisterRestClient(configKey = "catalogue")
public interface CatalogueClient {
    @GET
    @Path("/{id}")
    CatalogueExercise getExercise(@PathParam("id") UUID id);    
}
