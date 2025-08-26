package pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.CreateIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.FindIncidentsUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.ResolveIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident.UpdateIncidentUseCase;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentCreateDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IncidentService implements pe.edu.vallegrande.vg_ms_claims_incidents.application.services.IncidentService {

    private final IncidentRepository incidentRepository;
    private final CreateIncidentUseCase createIncidentUseCase;
    private final FindIncidentsUseCase findIncidentsUseCase;
    private final UpdateIncidentUseCase updateIncidentUseCase;
    private final ResolveIncidentUseCase resolveIncidentUseCase;

    public IncidentService(IncidentRepository incidentRepository,
                          CreateIncidentUseCase createIncidentUseCase,
                          FindIncidentsUseCase findIncidentsUseCase,
                          UpdateIncidentUseCase updateIncidentUseCase,
                          ResolveIncidentUseCase resolveIncidentUseCase) {
        this.incidentRepository = incidentRepository;
        this.createIncidentUseCase = createIncidentUseCase;
        this.findIncidentsUseCase = findIncidentsUseCase;
        this.updateIncidentUseCase = updateIncidentUseCase;
        this.resolveIncidentUseCase = resolveIncidentUseCase;
    }

    @Override
    public Flux<IncidentDTO> findAll() {
        log.info("Delegando búsqueda de todos los incidentes al caso de uso");
        return findIncidentsUseCase.findAllActive();
    }

    @Override
    public Mono<IncidentDTO> findById(String id) {
        log.info("Buscando incidente con ID: {}", id);
        return incidentRepository.findById(id)
                .map(this::convertToDTO)
                .doOnSuccess(incident -> log.info("Incidente encontrado: {}", incident != null ? incident.getIncidentCode() : "null"))
                .doOnError(error -> log.error("Error al buscar incidente con ID {}: {}", id, error.getMessage()));
    }

    @Override
    public Mono<IncidentDTO> save(IncidentDTO incidentDTO) {
        log.info("Delegando creación de incidente al caso de uso: {}", incidentDTO.getIncidentCode());
        
        // Convertir IncidentDTO a IncidentCreateDTO para el caso de uso
        IncidentCreateDTO createDTO = convertToCreateDTO(incidentDTO);
        return createIncidentUseCase.execute(createDTO);
    }

    @Override
    public Mono<IncidentDTO> update(String id, IncidentDTO incidentDTO) {
        log.info("Delegando actualización de incidente al caso de uso: {}", id);
        return updateIncidentUseCase.execute(id, incidentDTO);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        log.info("Eliminando incidente con ID: {}", id);
        return incidentRepository.findById(id)
                .flatMap(incident -> {
                    log.debug("Marcando incidente como INACTIVE: {}", incident.getIncidentCode());
                    incident.setRecordStatus("INACTIVE");
                    return incidentRepository.save(incident);
                })
                .then()
                .doOnSuccess(v -> log.info("Incidente eliminado exitosamente: {}", id))
                .doOnError(error -> log.error("Error al eliminar incidente con ID {}: {}", id, error.getMessage()));
    }

    @Override
    public Mono<IncidentDTO> restoreById(String id) {
        log.info("Restaurando incidente con ID: {}", id);
        return incidentRepository.findById(id)
                .flatMap(incident -> {
                    log.debug("Marcando incidente como ACTIVE: {}", incident.getIncidentCode());
                    incident.setRecordStatus("ACTIVE");
                    return incidentRepository.save(incident);
                })
                .map(this::convertToDTO)
                .doOnSuccess(restored -> log.info("Incidente restaurado exitosamente: {}", restored.getIncidentCode()))
                .doOnError(error -> log.error("Error al restaurar incidente con ID {}: {}", id, error.getMessage()));
    }

    @Override
    public Flux<IncidentDTO> findByOrganizationId(String organizationId) {
        log.info("Delegando búsqueda por organización al caso de uso: {}", organizationId);
        return findIncidentsUseCase.findByOrganization(organizationId);
    }

    @Override
    public Flux<IncidentDTO> findByIncidentTypeId(String incidentTypeId) {
        log.info("Buscando incidentes por tipoId: {}", incidentTypeId);
        return incidentRepository.findByIncidentTypeId(incidentTypeId)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por tipoId completada"));
    }

    @Override
    public Flux<IncidentDTO> findBySeverity(String severity) {
        log.info("Delegando búsqueda por severidad al caso de uso: {}", severity);
        return findIncidentsUseCase.findBySeverity(severity);
    }

    @Override
    public Flux<IncidentDTO> findByResolvedStatus(Boolean resolved) {
        log.info("Buscando incidentes por estado de resolución: {}", resolved);
        return incidentRepository.findByResolved(resolved)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por estado de resolución completada"));
    }

    @Override
    public Flux<IncidentDTO> findByStatus(String status) {
        log.info("Buscando incidentes por estado: {}", status);
        return incidentRepository.findByStatus(status)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por estado completada"));
    }

    @Override
    public Flux<IncidentDTO> findByRecordStatus(String recordStatus) {
        log.info("Buscando incidentes por recordStatus: {}", recordStatus);
        return incidentRepository.findByRecordStatus(recordStatus)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por recordStatus completada"));
    }

    @Override
    public Flux<IncidentDTO> findByIncidentCategory(String incidentCategory) {
        log.info("Buscando incidentes por categoría: {}", incidentCategory);
        return incidentRepository.findByIncidentCategory(incidentCategory)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por categoría completada"));
    }

    @Override
    public Flux<IncidentDTO> findByZoneId(String zoneId) {
        log.info("Buscando incidentes por zona: {}", zoneId);
        return incidentRepository.findByZoneId(zoneId)
                .map(this::convertToDTO)
                .doOnComplete(() -> log.info("Búsqueda por zona completada"));
    }

    @Override
    public Flux<IncidentDTO> findByAssignedToUserId(String assignedToUserId) {
        log.info("Delegando búsqueda de incidentes pendientes por usuario al caso de uso: {}", assignedToUserId);
        return findIncidentsUseCase.findPendingByAssignedUser(assignedToUserId);
    }

    @Override
    public Flux<IncidentDTO> findByResolvedByUserId(String resolvedByUserId) {
        log.info("Delegando búsqueda de incidentes resueltos por usuario al caso de uso: {}", resolvedByUserId);
        return findIncidentsUseCase.findResolvedByUser(resolvedByUserId);
    }

    @Override
    public Mono<IncidentDTO> resolveIncident(String id, IncidentDTO incidentDTO) {
        log.info("Delegando resolución de incidente al caso de uso: {}", id);
        return resolveIncidentUseCase.execute(id, incidentDTO);
    }

    @Override
    public Mono<IncidentDTO> completeIncident(String id, IncidentDTO incidentDTO) {
        log.info("Completando incidente con ID: {}", id);
        return incidentRepository.findById(id)
                .flatMap(existingIncident -> {
                    log.debug("Incidente encontrado para completar: {}", existingIncident.getIncidentCode());

                    // Completar campos faltantes solo si son nulos
                    if (existingIncident.getIncidentCode() == null && incidentDTO.getIncidentCode() != null) {
                        existingIncident.setIncidentCode(incidentDTO.getIncidentCode());
                        log.debug("Completando incidentCode: {}", incidentDTO.getIncidentCode());
                    }

                    if (existingIncident.getStatus() == null) {
                        existingIncident.setStatus("REPORTED");
                        log.debug("Completando status: REPORTED");
                    }

                    if (existingIncident.getRecordStatus() == null) {
                        existingIncident.setRecordStatus("ACTIVE");
                        log.debug("Completando recordStatus: ACTIVE");
                    }

                    if (existingIncident.getResolved() == null) {
                        existingIncident.setResolved(false);
                        log.debug("Completando resolved: false");
                    }

                    return incidentRepository.save(existingIncident);
                })
                .map(this::convertToDTO)
                .doOnSuccess(completed -> log.info("Incidente completado exitosamente: {}", completed.getIncidentCode()))
                .doOnError(error -> log.error("Error al completar incidente con ID {}: {}", id, error.getMessage()));
    }

    /**
     * Convierte IncidentDTO a IncidentCreateDTO.
     */
    private IncidentCreateDTO convertToCreateDTO(IncidentDTO incidentDTO) {
        IncidentCreateDTO createDTO = new IncidentCreateDTO();
        createDTO.setIncidentCode(incidentDTO.getIncidentCode());
        createDTO.setOrganizationId(incidentDTO.getOrganizationId());
        createDTO.setIncidentTypeId(incidentDTO.getIncidentTypeId());
        createDTO.setIncidentCategory(incidentDTO.getIncidentCategory());
        createDTO.setZoneId(incidentDTO.getZoneId());
        createDTO.setIncidentDate(incidentDTO.getIncidentDate());
        createDTO.setTitle(incidentDTO.getTitle());
        createDTO.setDescription(incidentDTO.getDescription());
        createDTO.setSeverity(incidentDTO.getSeverity());
        createDTO.setStatus(incidentDTO.getStatus());
        createDTO.setAffectedBoxesCount(incidentDTO.getAffectedBoxesCount());
        createDTO.setReportedByUserId(incidentDTO.getReportedByUserId());
        createDTO.setAssignedToUserId(incidentDTO.getAssignedToUserId());
        createDTO.setResolvedByUserId(incidentDTO.getResolvedByUserId());
        createDTO.setResolved(incidentDTO.getResolved());
        createDTO.setResolutionNotes(incidentDTO.getResolutionNotes());
        createDTO.setRecordStatus(incidentDTO.getRecordStatus());
        return createDTO;
    }

    private IncidentDTO convertToDTO(Incident incident) {
        try {
            if (incident == null) {
                log.error("Error: Incident es null en convertToDTO");
                throw new IllegalArgumentException("El incidente no puede ser null");
            }

            IncidentDTO incidentDTO = new IncidentDTO();
            BeanUtils.copyProperties(incident, incidentDTO);
            return incidentDTO;
        } catch (Exception e) {
            log.error("Error al convertir Incident a DTO: {}", e.getMessage(), e);
            throw e;
        }
    }

    private Incident convertToEntity(IncidentDTO incidentDTO) {
        try {
            if (incidentDTO == null) {
                log.error("Error: IncidentDTO es null en convertToEntity");
                throw new IllegalArgumentException("El IncidentDTO no puede ser null");
            }

            Incident incident = new Incident();
            BeanUtils.copyProperties(incidentDTO, incident);
            return incident;
        } catch (Exception e) {
            log.error("Error al convertir DTO a Incident: {}", e.getMessage(), e);
            throw e;
        }
    }
}