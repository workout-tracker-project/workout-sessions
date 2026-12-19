package io.github.pusnejc.workouttracker.sessions.services.catalogue;

import java.util.UUID;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueExerciseNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueUnavailableException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class RestCatalogueLookup implements CatalogueLookup {
    
    private final CatalogueClient catalogueClient;

    @Inject
    public RestCatalogueLookup(@RestClient CatalogueClient catalogueClient) {
        this.catalogueClient = catalogueClient;
    }

    @Override
    public CatalogueExercise getExercise(UUID id) {
        try {
            return catalogueClient.getExercise(id);
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == 404) {
                throw new CatalogueExerciseNotFoundException(id);
            }
            throw new CatalogueUnavailableException(e); // 500, 503, ...
        } catch (ProcessingException e) {   //no response
            throw new CatalogueUnavailableException(e);
        }
    }
}
