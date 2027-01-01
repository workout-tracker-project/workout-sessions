package io.github.pusnejc.workouttracker.sessions.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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

import java.math.BigDecimal;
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
import io.github.pusnejc.workouttracker.sessions.services.catalogue.CatalogueLookup;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueExerciseNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ExerciseAlreadyAddedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionAlreadyCompletedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionExerciseNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionHasNoSetsException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SetNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionPage;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionSummary;

@ExtendWith(MockitoExtension.class)
class SessionServiceImplTest {

    @Mock
    private SessionDao sessionDao;
    @Mock
    private CatalogueLookup catalogueLookup;
    @Mock
    private SessionExerciseWriter sessionExerciseWriter;
    @InjectMocks
    private SessionServiceImpl sessionService;

    @Captor
    private ArgumentCaptor<Session> sessionCaptor;

    @Test
    void startSessionCreatesAnActiveSession() {
        when(sessionDao.existsActive()).thenReturn(false);
        when(sessionDao.create(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Session started = sessionService.startSession();

        verify(sessionDao).create(sessionCaptor.capture());
        Session created = sessionCaptor.getValue();
        assertEquals(SessionStatus.ACTIVE, created.status());
        assertNotNull(created.startedAt());
        assertTrue(created.exercises().isEmpty());
        assertSame(created, started);
    }

    @Test
    void startSessionThrowsWhenAnActiveSessionExists() {
        when(sessionDao.existsActive()).thenReturn(true);

        assertThrows(ActiveSessionExistsException.class, () -> sessionService.startSession());

        verify(sessionDao, never()).create(any());
    }

    @Test
    void getSessionReturnsTheSessionFromStorage() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());

        when(sessionDao.findById(session.id())).thenReturn(Optional.of(session));

        assertSame(session, sessionService.getSession(session.id()));
    }

    @Test
    void getSessionThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(sessionDao.findById(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionService.getSession(id));
    }

    @Test
    void listSessionsReturnsThePageFromStorage() {
        SessionPage page = new SessionPage(List.of(
                new SessionSummary(UUID.randomUUID(), OffsetDateTime.now(), null),
                new SessionSummary(UUID.randomUUID(), OffsetDateTime.now(), null)), 2, 1, 4);

        when(sessionDao.findPage(SessionStatus.ACTIVE, null, null, 2, 1)).thenReturn(page);

        assertSame(page, sessionService.listSessions(SessionStatus.ACTIVE, null, null, 2, 1));
    }

    @Captor
    private ArgumentCaptor<OffsetDateTime> finishedAtCaptor;

    @Test
    void completeSessionReturnsTheCompletedSessionFromStorage() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(
                        new SessionExercise(UUID.randomUUID(), UUID.randomUUID(), "Barbell Row",
                                List.of(
                                        new ExerciseSet(UUID.randomUUID(), BigDecimal.valueOf(10.0), 5))),
                        new SessionExercise(UUID.randomUUID(), UUID.randomUUID(), "Dumbbell Row",
                                List.of())));
        Session completed = new Session(session.id(), session.startedAt(), OffsetDateTime.now(), session.exercises());

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));
        when(sessionDao.complete(eq(session.id()), any())).thenReturn(completed);

        assertSame(completed, sessionService.completeSession(session.id()));

        verify(sessionDao).complete(eq(session.id()), finishedAtCaptor.capture());
        assertNotNull(finishedAtCaptor.getValue());
    }

    @Test
    void completeSessionThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(sessionDao.findByIdForUpdate(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionService.completeSession(id));
        verify(sessionDao, never()).complete(any(), any());
    }

    @Test
    void completeSessionThrowsWhenTheSessionIsAlreadyCompleted() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(), List.of());

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));

        assertThrows(SessionAlreadyCompletedException.class, () -> sessionService.completeSession(session.id()));
        verify(sessionDao, never()).complete(any(), any());
    }

    @Test
    void completeSessionThrowsWhenTheSessionHasNoExercises() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));

        assertThrows(SessionHasNoSetsException.class, () -> sessionService.completeSession(session.id()));
        verify(sessionDao, never()).complete(any(), any());
    }

    @Test
    void completeSessionThrowsWhenNoExerciseHasSets() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(
                        new SessionExercise(UUID.randomUUID(), UUID.randomUUID(), "Barbell Row", List.of()),
                        new SessionExercise(UUID.randomUUID(), UUID.randomUUID(), "Dumbbell Row", List.of())));

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));

        assertThrows(SessionHasNoSetsException.class, () -> sessionService.completeSession(session.id()));
        verify(sessionDao, never()).complete(any(), any());
    }

    @Test
    void deleteSessionDeletesTheSessionFromStorage() {
        UUID id = UUID.randomUUID();
        Session session = new Session(id, OffsetDateTime.now(), null, List.of());

        when(sessionDao.findByIdForUpdate(id)).thenReturn(Optional.of(session));
        when(sessionDao.delete(id)).thenReturn(true);

        assertDoesNotThrow(() -> sessionService.deleteSession(id));
    }

    @Test
    void deleteSessionThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(sessionDao.findByIdForUpdate(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionService.deleteSession(id));
        verify(sessionDao, never()).delete(any());
    }

    @Test
    void addExercisePassesTheCatalogueExerciseToTheWriter() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());
        CatalogueExercise catalogueExercise = new CatalogueExercise(UUID.randomUUID(), "Barbell Overhead Press");
        SessionExercise stored = new SessionExercise(UUID.randomUUID(), catalogueExercise.id(),
                catalogueExercise.name(), List.of());

        when(sessionDao.findById(session.id())).thenReturn(Optional.of(session));
        when(catalogueLookup.getExercise(catalogueExercise.id())).thenReturn(catalogueExercise);
        when(sessionExerciseWriter.add(session.id(), catalogueExercise)).thenReturn(stored);

        SessionExercise added = sessionService.addExercise(session.id(), catalogueExercise.id());

        assertSame(stored, added);
    }

    @Test
    void addExerciseThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(sessionDao.findById(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionService.addExercise(id, UUID.randomUUID()));
        verify(catalogueLookup, never()).getExercise(any());
        verify(sessionExerciseWriter, never()).add(any(), any());
    }

    @Test
    void addExerciseThrowsWhenTheSessionIsAlreadyCompleted() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(), List.of());

        when(sessionDao.findById(session.id())).thenReturn(Optional.of(session));

        assertThrows(SessionAlreadyCompletedException.class,
                () -> sessionService.addExercise(session.id(), UUID.randomUUID()));
        verify(catalogueLookup, never()).getExercise(any());
        verify(sessionExerciseWriter, never()).add(any(), any());
    }

    @Test
    void addExerciseThrowsWhenTheExerciseIsAlreadyInTheSession() {
        UUID catalogueExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(UUID.randomUUID(), catalogueExerciseId, "Barbell Row", List.of())));

        when(sessionDao.findById(session.id())).thenReturn(Optional.of(session));

        assertThrows(ExerciseAlreadyAddedException.class,
                () -> sessionService.addExercise(session.id(), catalogueExerciseId));
        verify(catalogueLookup, never()).getExercise(any());
        verify(sessionExerciseWriter, never()).add(any(), any());
    }

    @Test
    void addExerciseThrowsWhenTheExerciseIsNotInTheCatalogue() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());
        UUID catalogueExerciseId = UUID.randomUUID();

        when(sessionDao.findById(session.id())).thenReturn(Optional.of(session));
        when(catalogueLookup.getExercise(catalogueExerciseId))
                .thenThrow(new CatalogueExerciseNotFoundException(catalogueExerciseId));

        assertThrows(CatalogueExerciseNotFoundException.class,
                () -> sessionService.addExercise(session.id(), catalogueExerciseId));
        verify(sessionExerciseWriter, never()).add(any(), any());
    }

    @Test
    void deleteExerciseDeletesTheSessionExerciseFromStorage() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Barbell Row", List.of())));

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));
        when(sessionDao.deleteExercise(session.id(), sessionExerciseId)).thenReturn(true);

        sessionService.deleteExercise(session.id(), sessionExerciseId);

        verify(sessionDao).deleteExercise(session.id(), sessionExerciseId);
    }

    @Test
    void deleteExerciseDeletesFromACompletedSession() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(),
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Barbell Row", List.of())));

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));
        when(sessionDao.deleteExercise(session.id(), sessionExerciseId)).thenReturn(true);

        sessionService.deleteExercise(session.id(), sessionExerciseId);

        verify(sessionDao).deleteExercise(session.id(), sessionExerciseId);
    }

    @Test
    void deleteExerciseThrowsWhenTheSessionDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(sessionDao.findByIdForUpdate(id)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> sessionService.deleteExercise(id, UUID.randomUUID()));
        verify(sessionDao, never()).deleteExercise(any(), any());
    }

    @Test
    void deleteExerciseThrowsWhenTheSessionExerciseDoesNotExist() {
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null, List.of());
        UUID sessionExerciseId = UUID.randomUUID();

        when(sessionDao.findByIdForUpdate(session.id())).thenReturn(Optional.of(session));
        when(sessionDao.deleteExercise(session.id(), sessionExerciseId)).thenReturn(false);

        assertThrows(SessionExerciseNotFoundException.class,
                () -> sessionService.deleteExercise(session.id(), sessionExerciseId));
    }

    @Captor
    private ArgumentCaptor<ExerciseSet> addExerciseSetCaptor;

    @Test
    void addSetReturnsTheCreatedSetFromStorage() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise", List.of())));
        ExerciseSet stored = new ExerciseSet(UUID.randomUUID(), BigDecimal.valueOf(10.0), 5);

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.addSet(eq(sessionExerciseId), any())).thenReturn(stored);

        ExerciseSet added = sessionService.addSet(sessionExerciseId, BigDecimal.valueOf(10.0), 5);

        assertSame(stored, added);

        verify(sessionDao).addSet(eq(sessionExerciseId), addExerciseSetCaptor.capture());
        ExerciseSet captured = addExerciseSetCaptor.getValue();
        assertNotNull(captured.id());
        assertEquals(BigDecimal.valueOf(10.0), captured.weightKg());
        assertEquals(5, captured.reps());
    }

    @Test
    void addSetThrowsWhenTheSessionExerciseDoesNotExist() {
        UUID sessionExerciseId = UUID.randomUUID();

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.empty());

        assertThrows(SessionExerciseNotFoundException.class,
                () -> sessionService.addSet(sessionExerciseId, BigDecimal.valueOf(10.0), 5));
        verify(sessionDao, never()).addSet(any(), any());
    }

    @Test
    void addSetThrowsWhenTheSessionIsAlreadyCompleted() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(),
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise", List.of())));

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));

        assertThrows(SessionAlreadyCompletedException.class,
                () -> sessionService.addSet(sessionExerciseId, BigDecimal.valueOf(10.0), 5));
        verify(sessionDao, never()).addSet(any(), any());
    }

    @Captor
    private ArgumentCaptor<ExerciseSet> editExerciseSetCaptor;

    @Test
    void editSetReturnsTheUpdatedSetFromStorage() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));
        ExerciseSet updated = new ExerciseSet(setId, BigDecimal.valueOf(12.5), 6);

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.updateSet(eq(sessionExerciseId), any())).thenReturn(updated);

        ExerciseSet edited = sessionService.editSet(sessionExerciseId, setId, BigDecimal.valueOf(12.5), 6);

        assertSame(updated, edited);

        verify(sessionDao).updateSet(eq(sessionExerciseId), editExerciseSetCaptor.capture());
        ExerciseSet captured = editExerciseSetCaptor.getValue();
        assertEquals(setId, captured.id());
        assertEquals(BigDecimal.valueOf(12.5), captured.weightKg());
        assertEquals(6, captured.reps());
    }

    @Test
    void editSetKeepsTheRepsWhenOnlyTheWeightIsGiven() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));
        ExerciseSet updated = new ExerciseSet(setId, BigDecimal.valueOf(12.5), 5);

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.updateSet(eq(sessionExerciseId), any())).thenReturn(updated);

        ExerciseSet edited = sessionService.editSet(sessionExerciseId, setId, BigDecimal.valueOf(12.5), null);

        assertSame(updated, edited);

        verify(sessionDao).updateSet(eq(sessionExerciseId), editExerciseSetCaptor.capture());
        ExerciseSet captured = editExerciseSetCaptor.getValue();
        assertEquals(setId, captured.id());
        assertEquals(BigDecimal.valueOf(12.5), captured.weightKg());
        assertEquals(5, captured.reps());
    }

    @Test
    void editSetKeepsTheWeightWhenOnlyTheRepsAreGiven() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));
        ExerciseSet updated = new ExerciseSet(setId, BigDecimal.valueOf(10.0), 6);

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.updateSet(eq(sessionExerciseId), any())).thenReturn(updated);

        ExerciseSet edited = sessionService.editSet(sessionExerciseId, setId, null, 6);

        assertSame(updated, edited);

        verify(sessionDao).updateSet(eq(sessionExerciseId), editExerciseSetCaptor.capture());
        ExerciseSet captured = editExerciseSetCaptor.getValue();
        assertEquals(setId, captured.id());
        assertEquals(BigDecimal.valueOf(10.0), captured.weightKg());
        assertEquals(6, captured.reps());
    }

    @Test
    void editSetEditsASetInACompletedSession() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(),
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));
        ExerciseSet updated = new ExerciseSet(setId, BigDecimal.valueOf(12.5), 6);

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.updateSet(eq(sessionExerciseId), any())).thenReturn(updated);

        ExerciseSet edited = sessionService.editSet(sessionExerciseId, setId, BigDecimal.valueOf(12.5), 6);

        assertSame(updated, edited);

        verify(sessionDao).updateSet(eq(sessionExerciseId), editExerciseSetCaptor.capture());
        ExerciseSet captured = editExerciseSetCaptor.getValue();
        assertEquals(setId, captured.id());
        assertEquals(BigDecimal.valueOf(12.5), captured.weightKg());
        assertEquals(6, captured.reps());
    }

    @Test
    void editSetThrowsWhenTheSessionExerciseDoesNotExist() {
        UUID sessionExerciseId = UUID.randomUUID();

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.empty());

        assertThrows(SessionExerciseNotFoundException.class,
                () -> sessionService.editSet(sessionExerciseId, UUID.randomUUID(), BigDecimal.valueOf(10.0), 5));
        verify(sessionDao, never()).updateSet(any(), any());
    }

    @Test
    void editSetThrowsWhenTheSetDoesNotExist() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Lateral Raise",
                        List.of(new ExerciseSet(UUID.randomUUID(), BigDecimal.valueOf(10.0), 5)))));

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));

        assertThrows(SetNotFoundException.class,
                () -> sessionService.editSet(sessionExerciseId, UUID.randomUUID(), BigDecimal.valueOf(10.0), 5));
        verify(sessionDao, never()).updateSet(any(), any());
    }

    @Test
    void deleteSetDeletesTheSetFromStorage() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Leg Extension",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.deleteSet(sessionExerciseId, setId)).thenReturn(true);

        sessionService.deleteSet(sessionExerciseId, setId);

        verify(sessionDao).deleteSet(sessionExerciseId, setId);
    }

    @Test
    void deleteSetDeletesFromACompletedSession() {
        UUID setId = UUID.randomUUID();
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(),
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Leg Extension",
                        List.of(new ExerciseSet(setId, BigDecimal.valueOf(10.0), 5)))));

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.deleteSet(sessionExerciseId, setId)).thenReturn(true);

        sessionService.deleteSet(sessionExerciseId, setId);

        verify(sessionDao).deleteSet(sessionExerciseId, setId);
    }

    @Test
    void deleteSetThrowsWhenTheSessionExerciseDoesNotExist() {
        UUID sessionExerciseId = UUID.randomUUID();

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.empty());

        assertThrows(SessionExerciseNotFoundException.class,
                () -> sessionService.deleteSet(sessionExerciseId, UUID.randomUUID()));

        verify(sessionDao, never()).deleteSet(any(), any());
    }

    @Test
    void deleteSetThrowsWhenTheSetDoesNotExist() {
        UUID sessionExerciseId = UUID.randomUUID();
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(), null,
                List.of(new SessionExercise(sessionExerciseId, UUID.randomUUID(), "Leg Extension",
                        List.of(new ExerciseSet(UUID.randomUUID(), BigDecimal.valueOf(10.0), 5)))));
        UUID setId = UUID.randomUUID();

        when(sessionDao.findByEntryIdForUpdate(sessionExerciseId)).thenReturn(Optional.of(session));
        when(sessionDao.deleteSet(sessionExerciseId, setId)).thenReturn(false);

        assertThrows(SetNotFoundException.class,
                () -> sessionService.deleteSet(sessionExerciseId, setId));
    }
}
