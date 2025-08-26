package pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.RecursoNoEncontradoException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Flux;

/**
 * Caso de uso para obtener incidentes por criterios específicos.
 * 
 * Responsabilidades:
 * - Buscar incidentes según diferentes criterios
 * - Aplicar filtros de negocio
 * - Retornar solo incidentes activos por defecto
 * - Proporcionar diferentes vistas de los datos
 * 
 * Criterios de búsqueda soportados:
 * - Por organización
 * - Por tipo de incidente
 * - Por severidad
 * - Por estado de resolución
 * - Por usuario asignado
 * - Por zona geográfica
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FindIncidentsUseCase {

    private final IncidentRepository incidentRepository;

    /**
     * Encuentra todos los incidentes activos.
     * 
     * @return Flux<IncidentDTO> Lista de incidentes activos
     */
    public Flux<IncidentDTO> findAllActive() {
        log.info("Iniciando caso de uso: Obtener todos los incidentes activos");
        
        return incidentRepository.findByRecordStatus("ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes activos completada"))
                .doOnError(error -> log.error("Error al obtener incidentes activos: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes por organización.
     * 
     * @param organizationId ID de la organización
     * @return Flux<IncidentDTO> Lista de incidentes de la organización
     */
    public Flux<IncidentDTO> findByOrganization(String organizationId) {
        log.info("Iniciando caso de uso: Obtener incidentes por organización: {}", organizationId);
        
        if (organizationId == null || organizationId.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El ID de organización es requerido"));
        }
        
        return incidentRepository.findByOrganizationIdAndRecordStatus(organizationId, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes por organización completada"))
                .doOnError(error -> log.error("Error al obtener incidentes por organización: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes por severidad.
     * 
     * @param severity Nivel de severidad
     * @return Flux<IncidentDTO> Lista de incidentes con la severidad especificada
     */
    public Flux<IncidentDTO> findBySeverity(String severity) {
        log.info("Iniciando caso de uso: Obtener incidentes por severidad: {}", severity);
        
        if (severity == null || severity.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("La severidad es requerida"));
        }
        
        return incidentRepository.findBySeverityAndRecordStatus(severity, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes por severidad completada"))
                .doOnError(error -> log.error("Error al obtener incidentes por severidad: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes pendientes (no resueltos) por usuario asignado.
     * 
     * @param assignedUserId ID del usuario asignado
     * @return Flux<IncidentDTO> Lista de incidentes pendientes del usuario
     */
    public Flux<IncidentDTO> findPendingByAssignedUser(String assignedUserId) {
        log.info("Iniciando caso de uso: Obtener incidentes pendientes por usuario: {}", assignedUserId);
        
        if (assignedUserId == null || assignedUserId.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El ID del usuario asignado es requerido"));
        }
        
        return incidentRepository.findByAssignedToUserIdAndResolvedAndRecordStatus(assignedUserId, false, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes pendientes por usuario completada"))
                .doOnError(error -> log.error("Error al obtener incidentes pendientes por usuario: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes críticos (alta severidad y no resueltos).
     * 
     * @return Flux<IncidentDTO> Lista de incidentes críticos
     */
    public Flux<IncidentDTO> findCriticalIncidents() {
        log.info("Iniciando caso de uso: Obtener incidentes críticos");
        
        return incidentRepository.findBySeverityAndResolvedAndRecordStatus("HIGH", false, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes críticos completada"))
                .doOnError(error -> log.error("Error al obtener incidentes críticos: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes por tipo y organización.
     * 
     * @param incidentTypeId ID del tipo de incidente
     * @param organizationId ID de la organización
     * @return Flux<IncidentDTO> Lista de incidentes filtrados
     */
    public Flux<IncidentDTO> findByTypeAndOrganization(String incidentTypeId, String organizationId) {
        log.info("Iniciando caso de uso: Obtener incidentes por tipo {} y organización {}", 
                incidentTypeId, organizationId);
        
        if (incidentTypeId == null || incidentTypeId.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El ID del tipo de incidente es requerido"));
        }
        
        if (organizationId == null || organizationId.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El ID de organización es requerido"));
        }
        
        return incidentRepository.findByIncidentTypeIdAndOrganizationIdAndRecordStatus(
                incidentTypeId, organizationId, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes por tipo y organización completada"))
                .doOnError(error -> log.error("Error al obtener incidentes por tipo y organización: {}", error.getMessage()));
    }

    /**
     * Encuentra incidentes resueltos por un usuario específico.
     * 
     * @param resolvedByUserId ID del usuario que resolvió
     * @return Flux<IncidentDTO> Lista de incidentes resueltos por el usuario
     */
    public Flux<IncidentDTO> findResolvedByUser(String resolvedByUserId) {
        log.info("Iniciando caso de uso: Obtener incidentes resueltos por usuario: {}", resolvedByUserId);
        
        if (resolvedByUserId == null || resolvedByUserId.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El ID del usuario que resolvió es requerido"));
        }
        
        return incidentRepository.findByResolvedByUserIdAndRecordStatus(resolvedByUserId, "ACTIVE")
                .map(this::mapToDTO)
                .doOnComplete(() -> log.info("Consulta de incidentes resueltos por usuario completada"))
                .doOnError(error -> log.error("Error al obtener incidentes resueltos por usuario: {}", error.getMessage()));
    }

    /**
     * Mapea la entidad a DTO de respuesta.
     */
    private IncidentDTO mapToDTO(Incident incident) {
        IncidentDTO dto = new IncidentDTO();
        dto.setId(incident.getId());
        dto.setIncidentCode(incident.getIncidentCode());
        dto.setOrganizationId(incident.getOrganizationId());
        dto.setIncidentTypeId(incident.getIncidentTypeId());
        dto.setIncidentCategory(incident.getIncidentCategory());
        dto.setZoneId(incident.getZoneId());
        dto.setIncidentDate(incident.getIncidentDate());
        dto.setTitle(incident.getTitle());
        dto.setDescription(incident.getDescription());
        dto.setSeverity(incident.getSeverity());
        dto.setStatus(incident.getStatus());
        dto.setAffectedBoxesCount(incident.getAffectedBoxesCount());
        dto.setReportedByUserId(incident.getReportedByUserId());
        dto.setAssignedToUserId(incident.getAssignedToUserId());
        dto.setResolvedByUserId(incident.getResolvedByUserId());
        dto.setResolved(incident.getResolved());
        dto.setResolutionNotes(incident.getResolutionNotes());
        dto.setRecordStatus(incident.getRecordStatus());
        
        return dto;
    }
}
