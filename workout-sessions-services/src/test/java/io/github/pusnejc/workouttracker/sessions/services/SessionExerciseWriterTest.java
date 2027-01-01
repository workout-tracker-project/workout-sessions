package io.github.pusnejc.workouttracker.sessions.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.pusnejc.workouttracker.sessions.services.catalogue.CatalogueExercise;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ExerciseAlreadyAddedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionAlreadyCompletedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;

@ExtendWith(MockitoExtension.class)
class SessionExerciseWriterTest {

    @Mock
    private SessionDao sessionDao;
    @InjectMocks
    private SessionExerciseWriter sessionExerciseWriter;

    @Captor
    private ArgumentCaptor<SessionExercise> sessionExerciseCaptor;

    @Test
    void addStoresTheEntryWithTheCatalogueName() {
        CatalogueExercise catalogueExercise = new CatalogueExercise(UUID.randomUUID(), "Preacher Curl");
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());
        SessionExercise stored = new SessionExercise(UUID.randomUUID(), catalogueExercise.id(),
                catalogueExercise.name(), List.of());

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));
        when(sessionDao.addExercise(any(), any())).thenReturn(stored);

        SessionExercise added = sessionExerciseWriter.add(session.id(), catalogueExercise);

        assertSame(stored, added);

        verify(sessionDao).addExercise(eq(session.id()), sessionExerciseCaptor.capture());
        SessionExercise captured = sessionExerciseCaptor.getValue();
        assertNotNull(captured.id());
        assertEquals(catalogueExercise.id(), captured.catalogueExerciseId());
        assertEquals(catalogueExercise.name(), captured.name());
        assertTrue(captured.sets().isEmpty());
    }

    @Test
    void addThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();
        CatalogueExercise catalogueExercise = new CatalogueExercise(UUID.randomUUID(), "Preacher Curl");

        when(sessionDao.findByIdForUpdate(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionExerciseWriter.add(id, catalogueExercise));
        verify(sessionDao, never()).addExercise(any(), any());
    }

    @Test
    void addThrowsWhenTheSessionIsAlreadyCompleted() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(), List.of());
        CatalogueExercise catalogueExercise = new CatalogueExercise(UUID.randomUUID(), "Preacher Curl");

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));

        assertThrows(SessionAlreadyCompletedException.class,
                () -> sessionExerciseWriter.add(session.id(), catalogueExercise));
        verify(sessionDao, never()).addExercise(any(), any());
    }

    @Test
    void addThrowsWhenTheExerciseIsAlreadyInTheSession() {
        CatalogueExercise catalogueExercise = new CatalogueExercise(UUID.randomUUID(), "Preacher Curl");
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(UUID.randomUUID(), catalogueExercise.id(), catalogueExercise.name(),
                        List.of())));

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));

        assertThrows(ExerciseAlreadyAddedException.class,
                () -> sessionExerciseWriter.add(session.id(), catalogueExercise));
        verify(sessionDao, never()).addExercise(any(), any());
    }
}
