package pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentCreateDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.DatosInvalidosException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CreateIncidentUseCase.
 * 
 * Casos de prueba:
 * 1. Creación exitosa de incidente con datos válidos
 * 2. Validación de campos requeridos
 * 3. Validación de código único
 * 4. Establecimiento de valores por defecto
 * 5. Manejo de errores
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateIncidentUseCase - Pruebas Unitarias")
class CreateIncidentUseCaseTest {

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private CreateIncidentUseCase createIncidentUseCase;

    private IncidentCreateDTO validCreateDTO;
    private Incident savedIncident;

    @BeforeEach
    void setUp() {
        validCreateDTO = createValidIncidentCreateDTO();
        savedIncident = createSavedIncident();
    }

    @Test
    @DisplayName("Debe crear incidente exitosamente con datos válidos")
    void shouldCreateIncidentSuccessfully() {
        // Arrange
        when(incidentRepository.findByIncidentCode(anyString())).thenReturn(Mono.empty());
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(savedIncident));

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .assertNext(result -> {
                    assertNotNull(result);
                    assertEquals("INC-001", result.getIncidentCode());
                    assertEquals("ORG-001", result.getOrganizationId());
                    assertEquals("Fuga de agua crítica", result.getTitle());
                    assertEquals("REPORTED", result.getStatus());
                    assertEquals(false, result.getResolved());
                    assertEquals("ACTIVE", result.getRecordStatus());
                    assertNotNull(result.getIncidentDate());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe fallar cuando el código de incidente es nulo")
    void shouldFailWhenIncidentCodeIsNull() {
        // Arrange
        validCreateDTO.setIncidentCode(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("código del incidente es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el código de incidente está vacío")
    void shouldFailWhenIncidentCodeIsEmpty() {
        // Arrange
        validCreateDTO.setIncidentCode("   ");

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("código del incidente es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el ID de organización es nulo")
    void shouldFailWhenOrganizationIdIsNull() {
        // Arrange
        validCreateDTO.setOrganizationId(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("ID de la organización es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el tipo de incidente es nulo")
    void shouldFailWhenIncidentTypeIdIsNull() {
        // Arrange
        validCreateDTO.setIncidentTypeId(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("tipo de incidente es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el título es nulo")
    void shouldFailWhenTitleIsNull() {
        // Arrange
        validCreateDTO.setTitle(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("título del incidente es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando la descripción es nula")
    void shouldFailWhenDescriptionIsNull() {
        // Arrange
        validCreateDTO.setDescription(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("descripción del incidente es obligatoria"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el usuario reportador es nulo")
    void shouldFailWhenReportedByUserIdIsNull() {
        // Arrange
        validCreateDTO.setReportedByUserId(null);

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("ID del usuario que reporta es obligatorio"))
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando ya existe un incidente con el mismo código")
    void shouldFailWhenIncidentCodeAlreadyExists() {
        // Arrange
        when(incidentRepository.findByIncidentCode(anyString())).thenReturn(Mono.just(new Incident()));

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof DatosInvalidosException &&
                    error.getMessage().contains("Ya existe un incidente con el código"))
                .verify();
    }

    @Test
    @DisplayName("Debe establecer valores por defecto correctamente")
    void shouldSetDefaultValuesCorrectly() {
        // Arrange
        IncidentCreateDTO minimalDTO = new IncidentCreateDTO();
        minimalDTO.setIncidentCode("INC-002");
        minimalDTO.setOrganizationId("ORG-001");
        minimalDTO.setIncidentTypeId("TYPE-001");
        minimalDTO.setTitle("Incidente mínimo");
        minimalDTO.setDescription("Descripción mínima");
        minimalDTO.setReportedByUserId("USER-001");
        // No establecemos severidad ni categoría

        when(incidentRepository.findByIncidentCode(anyString())).thenReturn(Mono.empty());
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.just(savedIncident));

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(minimalDTO))
                .assertNext(result -> {
                    assertEquals("REPORTED", result.getStatus());
                    assertEquals(false, result.getResolved());
                    assertEquals("ACTIVE", result.getRecordStatus());
                    assertNotNull(result.getIncidentDate());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar errores del repositorio correctamente")
    void shouldHandleRepositoryErrorsCorrectly() {
        // Arrange
        when(incidentRepository.findByIncidentCode(anyString())).thenReturn(Mono.empty());
        when(incidentRepository.save(any(Incident.class))).thenReturn(Mono.error(new RuntimeException("Error de base de datos")));

        // Act & Assert
        StepVerifier.create(createIncidentUseCase.execute(validCreateDTO))
                .expectErrorMatches(error -> 
                    error instanceof RuntimeException &&
                    error.getMessage().equals("Error de base de datos"))
                .verify();
    }

    /**
     * Crea un DTO válido para pruebas.
     */
    private IncidentCreateDTO createValidIncidentCreateDTO() {
        IncidentCreateDTO dto = new IncidentCreateDTO();
        dto.setIncidentCode("INC-001");
        dto.setOrganizationId("ORG-001");
        dto.setIncidentTypeId("TYPE-001");
        dto.setIncidentCategory("WATER");
        dto.setZoneId("ZONE-001");
        dto.setTitle("Fuga de agua crítica");
        dto.setDescription("Fuga importante en tubería principal");
        dto.setSeverity("HIGH");
        dto.setAffectedBoxesCount(25);
        dto.setReportedByUserId("USER-001");
        dto.setAssignedToUserId("USER-002");
        return dto;
    }

    /**
     * Crea un incidente guardado para pruebas.
     */
    private Incident createSavedIncident() {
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
