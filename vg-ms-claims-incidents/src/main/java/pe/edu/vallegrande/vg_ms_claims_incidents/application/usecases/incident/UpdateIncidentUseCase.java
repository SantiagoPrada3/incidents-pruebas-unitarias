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
 * Caso de uso para actualizar un incidente existente.
 * 
 * Responsabilidades:
 * - Validar que el incidente existe y puede ser actualizado
 * - Aplicar reglas de negocio para la actualización
 * - Preservar información crítica que no debe cambiar
 * - Registrar la actualización
 * 
 * Reglas de negocio:
 * - Solo incidentes activos pueden ser actualizados
 * - Ciertos campos no pueden cambiarse una vez creados
 * - Los incidentes resueltos tienen restricciones de modificación
 * - Se debe mantener auditoría de cambios
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateIncidentUseCase {

    private final IncidentRepository incidentRepository;

    /**
     * Ejecuta el caso de uso de actualización de incidente.
     * 
     * @param incidentId ID del incidente a actualizar
     * @param updateData Datos de actualización
     * @return Mono<IncidentDTO> El incidente actualizado
     */
    public Mono<IncidentDTO> execute(String incidentId, IncidentDTO updateData) {
        log.info("Iniciando caso de uso: Actualizar incidente con ID: {}", incidentId);
        
        return findIncident(incidentId)
                .flatMap(incident -> validateCanBeUpdated(incident, updateData))
                .flatMap(incident -> applyUpdates(incident, updateData))
                .flatMap(incidentRepository::save)
                .map(this::mapToDTO)
                .doOnSuccess(result -> log.info("Incidente actualizado exitosamente: {}", result.getIncidentCode()))
                .doOnError(error -> log.error("Error al actualizar incidente {}: {}", incidentId, error.getMessage()));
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
     * Valida que el incidente puede ser actualizado.
     */
    private Mono<Incident> validateCanBeUpdated(Incident incident, IncidentDTO updateData) {
        log.debug("Validando si el incidente puede ser actualizado: {}", incident.getIncidentCode());
        
        // Validar que el incidente está activo
        if (!"ACTIVE".equals(incident.getRecordStatus())) {
            return Mono.error(new DatosInvalidosException(
                "No se puede actualizar un incidente inactivo: " + incident.getIncidentCode()));
        }
        
        // Validar que no se intente cambiar campos inmutables
        if (updateData.getIncidentCode() != null && 
            !updateData.getIncidentCode().equals(incident.getIncidentCode())) {
            return Mono.error(new DatosInvalidosException(
                "No se puede cambiar el código del incidente"));
        }
        
        if (updateData.getOrganizationId() != null && 
            !updateData.getOrganizationId().equals(incident.getOrganizationId())) {
            return Mono.error(new DatosInvalidosException(
                "No se puede cambiar la organización del incidente"));
        }
        
        if (updateData.getReportedByUserId() != null && 
            !updateData.getReportedByUserId().equals(incident.getReportedByUserId())) {
            return Mono.error(new DatosInvalidosException(
                "No se puede cambiar el usuario que reportó el incidente"));
        }
        
        // Si el incidente está resuelto, solo se pueden modificar campos específicos
        if (Boolean.TRUE.equals(incident.getResolved())) {
            validateResolvedIncidentUpdate(updateData);
        }
        
        return Mono.just(incident);
    }

    /**
     * Valida actualizaciones en incidentes resueltos.
     */
    private void validateResolvedIncidentUpdate(IncidentDTO updateData) {
        log.debug("Validando actualización de incidente resuelto");
        
        // En incidentes resueltos solo se puede actualizar:
        // - Notas de resolución (para agregar información adicional)
        // - Descripción (para aclarar detalles)
        // - Asignación (para reasignar mantenimiento)
        
        if (updateData.getStatus() != null && !"RESOLVED".equals(updateData.getStatus())) {
            throw new DatosInvalidosException(
                "No se puede cambiar el estado de un incidente resuelto");
        }
        
        if (updateData.getResolved() != null && !updateData.getResolved()) {
            throw new DatosInvalidosException(
                "No se puede marcar como no resuelto un incidente que ya está resuelto");
        }
    }

    /**
     * Aplica las actualizaciones al incidente.
     */
    private Mono<Incident> applyUpdates(Incident incident, IncidentDTO updateData) {
        log.debug("Aplicando actualizaciones al incidente: {}", incident.getIncidentCode());
        
        // Actualizar campos permitidos
        if (updateData.getIncidentTypeId() != null) {
            incident.setIncidentTypeId(updateData.getIncidentTypeId());
        }
        
        if (updateData.getIncidentCategory() != null) {
            incident.setIncidentCategory(updateData.getIncidentCategory());
        }
        
        if (updateData.getZoneId() != null) {
            incident.setZoneId(updateData.getZoneId());
        }
        
        if (updateData.getTitle() != null && !updateData.getTitle().trim().isEmpty()) {
            incident.setTitle(updateData.getTitle());
        }
        
        if (updateData.getDescription() != null && !updateData.getDescription().trim().isEmpty()) {
            incident.setDescription(updateData.getDescription());
        }
        
        if (updateData.getSeverity() != null) {
            incident.setSeverity(updateData.getSeverity());
        }
        
        if (updateData.getAffectedBoxesCount() != null) {
            incident.setAffectedBoxesCount(updateData.getAffectedBoxesCount());
        }
        
        if (updateData.getAssignedToUserId() != null) {
            incident.setAssignedToUserId(updateData.getAssignedToUserId());
        }
        
        // Solo actualizar status si no está resuelto
        if (!Boolean.TRUE.equals(incident.getResolved()) && updateData.getStatus() != null) {
            incident.setStatus(updateData.getStatus());
        }
        
        // Solo actualizar notas de resolución si se proporcionan
        if (updateData.getResolutionNotes() != null && !updateData.getResolutionNotes().trim().isEmpty()) {
            incident.setResolutionNotes(updateData.getResolutionNotes());
        }
        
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
