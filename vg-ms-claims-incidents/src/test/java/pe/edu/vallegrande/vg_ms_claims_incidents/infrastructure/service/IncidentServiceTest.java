package pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.CreateIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.FindIncidentsUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.ResolveIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.UpdateIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para IncidentService.
 * 
 * Casos de prueba:
 * 1. Delegación correcta a casos de uso
 * 2. Funcionalidades de negocio específicas
 * 3. Manejo de errores
 * 4. Conversión de DTOs
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IncidentService - Pruebas Unitarias")
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private CreateIncidentUseCase createIncidentUseCase;

    @Mock
    private FindIncidentsUseCase findIncidentsUseCase;

    @Mock
    private UpdateIncidentUseCase updateIncidentUseCase;

    @Mock
    private ResolveIncidentUseCase resolveIncidentUseCase;

    @InjectMocks
    private IncidentService incidentService;

    private IncidentDTO validIncidentDTO;
    private Incident validIncident;

    @BeforeEach
    void setUp() {
        validIncidentDTO = createValidIncidentDTO();
        validIncident = createValidIncident();
    }

    @Test
    @DisplayName("findAll() - Debe delegar al caso de uso FindIncidentsUseCase")
    void shouldDelegateFindAllToUseCase() {
        // Arrange
        when(findIncidentsUseCase.findAllActive()).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.findAll())
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findById() - Debe buscar incidente por ID correctamente")
    void shouldFindIncidentById() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.findById(incidentId))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                    assertEquals("Fuga de agua crítica", result.getTitle());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("save() - Debe delegar al caso de uso CreateIncidentUseCase")
    void shouldDelegateSaveToUseCase() {
        // Arrange
        when(createIncidentUseCase.execute(any())).thenReturn(Mono.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.save(validIncidentDTO))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("update() - Debe delegar al caso de uso UpdateIncidentUseCase")
    void shouldDelegateUpdateToUseCase() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        when(updateIncidentUseCase.execute(anyString(), any())).thenReturn(Mono.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.update(incidentId, validIncidentDTO))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("deleteById() - Debe marcar incidente como INACTIVE")
    void shouldMarkIncidentAsInactive() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(validIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.deleteById(incidentId))
                .verifyComplete();
    }

    @Test
    @DisplayName("restoreById() - Debe marcar incidente como ACTIVE")
    void shouldMarkIncidentAsActive() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        validIncident.setRecordStatus("INACTIVE");
        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(validIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.restoreById(incidentId))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByOrganizationId() - Debe delegar al caso de uso")
    void shouldDelegateFindByOrganizationToUseCase() {
        // Arrange
        String organizationId = "ORG-001";
        when(findIncidentsUseCase.findByOrganization(organizationId)).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.findByOrganizationId(organizationId))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("ORG-001", result.getOrganizationId());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findBySeverity() - Debe delegar al caso de uso")
    void shouldDelegateFindBySeverityToUseCase() {
        // Arrange
        String severity = "HIGH";
        when(findIncidentsUseCase.findBySeverity(severity)).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.findBySeverity(severity))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("HIGH", result.getSeverity());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByAssignedToUserId() - Debe delegar al caso de uso")
    void shouldDelegateFindByAssignedUserToUseCase() {
        // Arrange
        String assignedUserId = "USER-002";
        when(findIncidentsUseCase.findPendingByAssignedUser(assignedUserId)).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.findByAssignedToUserId(assignedUserId))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("USER-002", result.getAssignedToUserId());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByResolvedByUserId() - Debe delegar al caso de uso")
    void shouldDelegateFindByResolvedUserToUseCase() {
        // Arrange
        String resolvedUserId = "USER-003";
        when(findIncidentsUseCase.findResolvedByUser(resolvedUserId)).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.findByResolvedByUserId(resolvedUserId))
                .assertNext(result -> {
                    assertNotNull(result);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("resolveIncident() - Debe delegar al caso de uso")
    void shouldDelegateResolveToUseCase() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        IncidentDTO resolutionData = new IncidentDTO();
        resolutionData.setResolvedByUserId("USER-002");
        resolutionData.setResolutionNotes("Incidente resuelto");

        when(resolveIncidentUseCase.execute(anyString(), any())).thenReturn(Mono.just(validIncidentDTO));

        // Act & Assert
        StepVerifier.create(incidentService.resolveIncident(incidentId, resolutionData))
                .assertNext(result -> {
                    assertNotNull(result);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByIncidentTypeId() - Debe buscar por tipo de incidente")
    void shouldFindByIncidentTypeId() {
        // Arrange
        String incidentTypeId = "TYPE-001";
        when(incidentRepository.findByIncidentTypeId(incidentTypeId)).thenReturn(Flux.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.findByIncidentTypeId(incidentTypeId))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("TYPE-001", result.getIncidentTypeId());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByResolvedStatus() - Debe buscar por estado de resolución")
    void shouldFindByResolvedStatus() {
        // Arrange
        Boolean resolved = false;
        when(incidentRepository.findByResolved(resolved)).thenReturn(Flux.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.findByResolvedStatus(resolved))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals(false, result.getResolved());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("findByStatus() - Debe buscar por estado")
    void shouldFindByStatus() {
        // Arrange
        String status = "REPORTED";
        when(incidentRepository.findByStatus(status)).thenReturn(Flux.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.findByStatus(status))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("REPORTED", result.getStatus());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("completeIncident() - Debe completar campos faltantes")
    void shouldCompleteIncidentFields() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        Incident incompleteIncident = new Incident();
        incompleteIncident.setId(incidentId);
        incompleteIncident.setIncidentCode("INC-001");
        // Faltan otros campos

        IncidentDTO completionData = new IncidentDTO();
        completionData.setTitle("Título completado");
        completionData.setDescription("Descripción completada");

        when(incidentRepository.findById(incidentId)).thenReturn(Mono.just(incompleteIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(validIncident));

        // Act & Assert
        StepVerifier.create(incidentService.completeIncident(incidentId, completionData))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                })
                .verifyComplete();
    }

    /**
     * Crea un DTO válido de incidente para pruebas.
     */
    private IncidentDTO createValidIncidentDTO() {
        IncidentDTO dto = new IncidentDTO();
        dto.setId("64abc123def4567890123456");
        dto.setIncidentCode("INC-001");
        dto.setOrganizationId("ORG-001");
        dto.setIncidentTypeId("TYPE-001");
        dto.setIncidentCategory("WATER");
        dto.setZoneId("ZONE-001");
        dto.setIncidentDate(Instant.now());
        dto.setTitle("Fuga de agua crítica");
        dto.setDescription("Fuga importante en tubería principal");
        dto.setSeverity("HIGH");
        dto.setStatus("REPORTED");
        dto.setAffectedBoxesCount(25);
        dto.setReportedByUserId("USER-001");
        dto.setAssignedToUserId("USER-002");
        dto.setResolved(false);
        dto.setRecordStatus("ACTIVE");
        return dto;
    }

    /**
     * Crea un incidente válido para pruebas.
     */
    private Incident createValidIncident() {
        Incident incident = new Incident();
        incident.setId("64abc123def4567890123456");
        incident.setIncidentCode("INC-001");
        incident.setOrganizationId("ORG-001");
        incident.setIncidentTypeId("TYPE-001");
        incident.setIncidentCategory("WATER");
        incident.setZoneId("ZONE-001");
        incident.setIncidentDate(Instant.now());
        incident.setTitle("Fuga de agua crítica");
        incident.setDescription("Fuga importante en tubería principal");
        incident.setSeverity("HIGH");
        incident.setStatus("REPORTED");
        incident.setAffectedBoxesCount(25);
        incident.setReportedByUserId("USER-001");
        incident.setAssignedToUserId("USER-002");
        incident.setResolved(false);
        incident.setRecordStatus("ACTIVE");
        return incident;
    }
}
