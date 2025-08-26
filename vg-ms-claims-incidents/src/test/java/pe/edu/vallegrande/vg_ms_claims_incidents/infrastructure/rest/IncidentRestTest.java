package pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.services.IncidentService;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentCreateDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.DatosInvalidosException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.RecursoNoEncontradoException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Pruebas de integración para IncidentRest.
 * 
 * Casos de prueba:
 * 1. Endpoint de creación de incidentes
 * 2. Endpoint de obtención de incidentes
 * 3. Endpoint de resolución de incidentes
 * 4. Manejo de errores HTTP
 * 5. Validación de parámetros
 */
@WebFluxTest(IncidentRest.class)
@DisplayName("IncidentRest - Pruebas de Integración")
class IncidentRestTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private IncidentService incidentService;

    @Autowired
    private ObjectMapper objectMapper;

    private IncidentCreateDTO validCreateDTO;
    private IncidentDTO validIncidentDTO;

    @BeforeEach
    void setUp() {
        validCreateDTO = createValidIncidentCreateDTO();
        validIncidentDTO = createValidIncidentDTO();
    }

    @Test
    @DisplayName("POST /api/v1/incidents - Debe crear incidente exitosamente")
    void shouldCreateIncidentSuccessfully() {
        // Arrange
        when(incidentService.save(any(IncidentDTO.class))).thenReturn(Mono.just(validIncidentDTO));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validCreateDTO)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(IncidentDTO.class)
                .value(response -> {
                    assert response != null;
                    assert response.getIncidentCode().equals("INC-001");
                    assert response.getTitle().equals("Fuga de agua crítica");
                    assert response.getStatus().equals("REPORTED");
                });
    }

    @Test
    @DisplayName("POST /api/v1/incidents - Debe fallar con datos inválidos")
    void shouldFailWithInvalidData() {
        // Arrange
        IncidentCreateDTO invalidDTO = new IncidentCreateDTO();
        invalidDTO.setIncidentCode(""); // Código vacío
        
        when(incidentService.save(any(IncidentDTO.class)))
                .thenReturn(Mono.error(new DatosInvalidosException("El código del incidente es obligatorio")));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidDTO)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("GET /api/v1/incidents - Debe obtener todos los incidentes")
    void shouldGetAllIncidents() {
        // Arrange
        when(incidentService.findAll()).thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(IncidentDTO.class)
                .hasSize(1)
                .value(incidents -> {
                    assert incidents.get(0).getIncidentCode().equals("INC-001");
                });
    }

    @Test
    @DisplayName("GET /api/v1/incidents/{id} - Debe obtener incidente por ID")
    void shouldGetIncidentById() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        when(incidentService.findById(incidentId)).thenReturn(Mono.just(validIncidentDTO));

        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/{id}", incidentId)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(IncidentDTO.class)
                .value(response -> {
                    assert response != null;
                    assert response.getIncidentCode().equals("INC-001");
                });
    }

    @Test
    @DisplayName("GET /api/v1/incidents/{id} - Debe retornar 404 cuando no existe")
    void shouldReturn404WhenIncidentNotFound() {
        // Arrange
        String incidentId = "nonexistent";
        when(incidentService.findById(incidentId))
                .thenReturn(Mono.error(new RecursoNoEncontradoException("Incidente no encontrado")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/{id}", incidentId)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("PATCH /api/v1/incidents/{id}/resolve - Debe resolver incidente")
    void shouldResolveIncident() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        IncidentDTO resolutionData = new IncidentDTO();
        resolutionData.setResolvedByUserId("USER-002");
        resolutionData.setResolutionNotes("Incidente resuelto");

        IncidentDTO resolvedIncident = createValidIncidentDTO();
        resolvedIncident.setResolved(true);
        resolvedIncident.setStatus("RESOLVED");
        resolvedIncident.setResolvedByUserId("USER-002");
        resolvedIncident.setResolutionNotes("Incidente resuelto");

        when(incidentService.resolveIncident(anyString(), any(IncidentDTO.class)))
                .thenReturn(Mono.just(resolvedIncident));

        // Act & Assert
        webTestClient.patch()
                .uri("/api/v1/incidents/{id}/resolve", incidentId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(resolutionData)
                .exchange()
                .expectStatus().isOk()
                .expectBody(IncidentDTO.class)
                .value(response -> {
                    assert response != null;
                    assert response.getResolved().equals(true);
                    assert response.getStatus().equals("RESOLVED");
                });
    }

    @Test
    @DisplayName("PUT /api/v1/incidents/{id} - Debe actualizar incidente")
    void shouldUpdateIncident() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        IncidentDTO updateData = createValidIncidentDTO();
        updateData.setTitle("Título actualizado");

        when(incidentService.update(anyString(), any(IncidentDTO.class)))
                .thenReturn(Mono.just(updateData));

        // Act & Assert
        webTestClient.put()
                .uri("/api/v1/incidents/{id}", incidentId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateData)
                .exchange()
                .expectStatus().isOk()
                .expectBody(IncidentDTO.class)
                .value(response -> {
                    assert response != null;
                    assert response.getTitle().equals("Título actualizado");
                });
    }

    @Test
    @DisplayName("DELETE /api/v1/incidents/{id} - Debe eliminar incidente")
    void shouldDeleteIncident() {
        // Arrange
        String incidentId = "64abc123def4567890123456";
        when(incidentService.deleteById(incidentId)).thenReturn(Mono.empty());

        // Act & Assert
        webTestClient.delete()
                .uri("/api/v1/incidents/{id}", incidentId)
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    @DisplayName("GET /api/v1/incidents/organization/{organizationId} - Debe obtener por organización")
    void shouldGetIncidentsByOrganization() {
        // Arrange
        String organizationId = "ORG-001";
        when(incidentService.findByOrganizationId(organizationId))
                .thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/organization/{organizationId}", organizationId)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(IncidentDTO.class)
                .hasSize(1);
    }

    @Test
    @DisplayName("GET /api/v1/incidents/severity/{severity} - Debe obtener por severidad")
    void shouldGetIncidentsBySeverity() {
        // Arrange
        String severity = "HIGH";
        when(incidentService.findBySeverity(severity))
                .thenReturn(Flux.just(validIncidentDTO));

        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/severity/{severity}", severity)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(IncidentDTO.class)
                .hasSize(1);
    }

    @Test
    @DisplayName("GET /api/v1/incidents/test - Debe responder el endpoint de prueba")
    void shouldRespondToTestEndpoint() {
        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/test")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Endpoint de incidentes funcionando correctamente")
                .jsonPath("$.status").isEqualTo("OK");
    }

    @Test
    @DisplayName("GET /api/v1/incidents/ping - Debe responder el endpoint de ping")
    void shouldRespondToPingEndpoint() {
        // Act & Assert
        webTestClient.get()
                .uri("/api/v1/incidents/ping")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Backend funcionando correctamente")
                .jsonPath("$.status").isEqualTo("OK");
    }

    /**
     * Crea un DTO válido para creación de incidentes.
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
        dto.setStatus("REPORTED");
        dto.setAffectedBoxesCount(25);
        dto.setReportedByUserId("USER-001");
        dto.setAssignedToUserId("USER-002");
        dto.setResolved(false);
        dto.setRecordStatus("ACTIVE");
        return dto;
    }

    /**
     * Crea un DTO válido de incidente.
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
}
