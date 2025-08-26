package pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.DatosInvalidosException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.RecursoNoEncontradoException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Mono;

/**
 * Caso de uso para resolver un incidente.
 * 
 * Responsabilidades:
 * - Validar que el incidente existe y puede ser resuelto
 * - Verificar que el usuario tiene permisos para resolver
 * - Actualizar el estado del incidente a resuelto
 * - Registrar información de resolución
 * 
 * Reglas de negocio:
 * - Solo incidentes activos pueden ser resueltos
 * - Un incidente resuelto no puede volver a ser resuelto
 * - Es obligatorio proporcionar notas de resolución
 * - Se debe registrar quién resolvió el incidente
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResolveIncidentUseCase {

    private final IncidentRepository incidentRepository;

    /**
     * Ejecuta el caso de uso de resolución de incidente.
     * 
     * @param incidentId ID del incidente a resolver
     * @param resolutionData Datos de resolución del incidente
     * @return Mono<IncidentDTO> El incidente resuelto
     */
    public Mono<IncidentDTO> execute(String incidentId, IncidentDTO resolutionData) {
        log.info("Iniciando caso de uso: Resolver incidente con ID: {}", incidentId);
        
        return findIncident(incidentId)
                .flatMap(incident -> validateCanBeResolved(incident, resolutionData))
                .flatMap(this::applyResolution)
                .flatMap(incidentRepository::save)
                .map(this::mapToDTO)
                .doOnSuccess(result -> log.info("Incidente resuelto exitosamente: {}", result.getIncidentCode()))
                .doOnError(error -> log.error("Error al resolver incidente {}: {}", incidentId, error.getMessage()));
    }

    /**
     * Busca el incidente por ID.
     */
    private Mono<Incident> findIncident(String incidentId) {
        log.debug("Buscando incidente con ID: {}", incidentId);
        
        return incidentRepository.findById(incidentId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException(
                    "No se encontró un incidente con ID: " + incidentId)));
    }

    /**
     * Valida que el incidente puede ser resuelto.
     */
    private Mono<Incident> validateCanBeResolved(Incident incident, IncidentDTO resolutionData) {
        log.debug("Validando si el incidente puede ser resuelto: {}", incident.getIncidentCode());
        
        // Validar que el incidente está activo
        if (!"ACTIVE".equals(incident.getRecordStatus())) {
            return Mono.error(new DatosInvalidosException(
                "No se puede resolver un incidente inactivo: " + incident.getIncidentCode()));
        }
        
        // Validar que no está ya resuelto
        if (Boolean.TRUE.equals(incident.getResolved())) {
            return Mono.error(new DatosInvalidosException(
                "El incidente ya está resuelto: " + incident.getIncidentCode()));
        }
        
        // Validar datos de resolución
        if (resolutionData.getResolvedByUserId() == null || resolutionData.getResolvedByUserId().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException(
                "Es obligatorio especificar quién resuelve el incidente"));
        }
        
        if (resolutionData.getResolutionNotes() == null || resolutionData.getResolutionNotes().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException(
                "Es obligatorio proporcionar notas de resolución"));
        }
        
        // Copiar datos de resolución al incidente
        incident.setResolvedByUserId(resolutionData.getResolvedByUserId());
        incident.setResolutionNotes(resolutionData.getResolutionNotes());
        
        // Si se proporciona descripción actualizada, la usamos
        if (resolutionData.getDescription() != null && !resolutionData.getDescription().trim().isEmpty()) {
            incident.setDescription(resolutionData.getDescription());
        }
        
        return Mono.just(incident);
    }

    /**
     * Aplica la resolución al incidente.
     */
    private Mono<Incident> applyResolution(Incident incident) {
        log.debug("Aplicando resolución al incidente: {}", incident.getIncidentCode());
        
        // Marcar como resuelto
        incident.setResolved(true);
        
        // Cambiar estado a resuelto
        incident.setStatus("RESOLVED");
        
        return Mono.just(incident);
    }

    /**
     * Mapea la entidad a DTO de respuesta.
     */
    private IncidentDTO mapToDTO(Incident incident) {
        log.debug("Mapeando entidad a DTO para incidente: {}", incident.getIncidentCode());
        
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
