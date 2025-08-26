package pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.DatosInvalidosException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.RecursoNoEncontradoException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ResolveIncidentUseCase.
 * 
 * Casos de prueba:
 * 1. Resolución exitosa de incidente
 * 2. Validación de incidente existente
 * 3. Validación de estado activo
 * 4. Validación de incidente no resuelto previamente
 * 5. Validación de datos de resolución requeridos
 * 6. Manejo de errores
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ResolveIncidentUseCase - Pruebas Unitarias")
class ResolveIncidentUseCaseTest {

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private ResolveIncidentUseCase resolveIncidentUseCase;

    private String incidentId;
    private Incident activeIncident;
    private IncidentDTO resolutionData;
    private Incident resolvedIncident;

    @BeforeEach
    void setUp() {
        incidentId = "64abc123def4567890123456";
        activeIncident = createActiveIncident();
        resolutionData = createValidResolutionData();
        resolvedIncident = createResolvedIncident();
    }

    @Test
    @DisplayName("Debe resolver incidente exitosamente con datos válidos")
    void shouldResolveIncidentSuccessfully() {
        // Arrange
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(resolvedIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                    assertEquals(true, result.getResolved());
                    assertEquals("RESOLVED", result.getStatus());
                    assertEquals("USER-002", result.getResolvedByUserId());
                    assertEquals("Problema resuelto satisfactoriamente", result.getResolutionNotes());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe fallar cuando el incidente no existe")
    void shouldFailWhenIncidentNotFound() {
        // Arrange
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof RecursoNoEncontradoException &&
                    error.getMessage().contains("No se encontró un incidente con ID"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el incidente está inactivo")
    void shouldFailWhenIncidentIsInactive() {
        // Arrange
        activeIncident.setRecordStatus("INACTIVE");
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("No se puede resolver un incidente inactivo"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el incidente ya está resuelto")
    void shouldFailWhenIncidentAlreadyResolved() {
        // Arrange
        activeIncident.setResolved(true);
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("El incidente ya está resuelto"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando falta el usuario que resuelve")
    void shouldFailWhenResolvedByUserIdIsMissing() {
        // Arrange
        resolutionData.setResolvedByUserId(null);
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("Es obligatorio especificar quién resuelve el incidente"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando falta el usuario que resuelve (vacío)")
    void shouldFailWhenResolvedByUserIdIsEmpty() {
        // Arrange
        resolutionData.setResolvedByUserId("   ");
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("Es obligatorio especificar quién resuelve el incidente"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando faltan las notas de resolución")
    void shouldFailWhenResolutionNotesAreMissing() {
        // Arrange
        resolutionData.setResolutionNotes(null);
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("Es obligatorio proporcionar notas de resolución"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando las notas de resolución están vacías")
    void shouldFailWhenResolutionNotesAreEmpty() {
        // Arrange
        resolutionData.setResolutionNotes("   ");
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("Es obligatorio proporcionar notas de resolución"))
                .verify();
    }

    @Test
    @DisplayName("Debe actualizar la descripción si se proporciona")
    void shouldUpdateDescriptionWhenProvided() {
        // Arrange
        resolutionData.setDescription("Descripción actualizada durante la resolución");
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(resolvedIncident));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals(true, result.getResolved());
                    assertEquals("RESOLVED", result.getStatus());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar errores del repositorio al guardar")
    void shouldHandleRepositorySaveErrors() {
        // Arrange
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(activeIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.error(new RuntimeException("Error de base de datos")));

        // Act & Assert
        StepVerifier.create(resolveIncidentUseCase.execute(incidentId, resolutionData))
                .expectErrorMatches(error -> 
                    error instanceof RuntimeException &&
                    error.getMessage().equals("Error de base de datos"))
                .verify();
    }

    /**
     * Crea un incidente activo para pruebas.
     */
    private Incident createActiveIncident() {
        Incident incident = new Incident();
        incident.setId(incidentId);
        incident.setIncidentCode("INC-001");
        incident.setOrganizationId("ORG-001");
        incident.setIncidentTypeId("TYPE-001");
        incident.setTitle("Fuga de agua");
        incident.setDescription("Fuga en tubería principal");
        incident.setStatus("IN_PROGRESS");
        incident.setResolved(false);
        incident.setRecordStatus("ACTIVE");
        incident.setReportedByUserId("USER-001");
        incident.setAssignedToUserId("USER-002");
        return incident;
    }

    /**
     * Crea datos válidos de resolución para pruebas.
     */
    private IncidentDTO createValidResolutionData() {
        IncidentDTO dto = new IncidentDTO();
        dto.setResolvedByUserId("USER-002");
        dto.setResolutionNotes("Problema resuelto satisfactoriamente");
        return dto;
    }

    /**
     * Crea un incidente resuelto para pruebas.
     */
    private Incident createResolvedIncident() {
        Incident incident = createActiveIncident();
        incident.setResolved(true);
        incident.setStatus("RESOLVED");
        incident.setResolvedByUserId("USER-002");
        incident.setResolutionNotes("Problema resuelto satisfactoriamente");
        return incident;
    }
}
