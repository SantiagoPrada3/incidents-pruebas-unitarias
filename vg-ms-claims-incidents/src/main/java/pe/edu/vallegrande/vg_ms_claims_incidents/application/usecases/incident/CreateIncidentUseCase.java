package pe.edu.vallegrande.vg_ms_claims_incidents.application.usecases.incident;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentCreateDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.dto.IncidentDTO;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.exception.DatosInvalidosException;
import pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository.IncidentRepository;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

/**
 * Caso de uso para crear un nuevo incidente.
 * 
 * Responsabilidades:
 * - Validar los datos de entrada
 * - Generar código único de incidente
 * - Establecer valores por defecto
 * - Persistir el incidente en la base de datos
 * 
 * Reglas de negocio:
 * - El código de incidente debe ser único
 * - La fecha de incidente por defecto es la actual
 * - El estado inicial es "REPORTED"
 * - Un incidente nuevo nunca está resuelto
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CreateIncidentUseCase {

    private final IncidentRepository incidentRepository;

    /**
     * Ejecuta el caso de uso de creación de incidente.
     * 
     * @param createDTO Datos del incidente a crear
     * @return Mono<IncidentDTO> El incidente creado
     */
    public Mono<IncidentDTO> execute(IncidentCreateDTO createDTO) {
        log.info("Iniciando caso de uso: Crear incidente con código: {}", createDTO.getIncidentCode());
        
        return validateBusinessRules(createDTO)
                .flatMap(this::mapToEntity)
                .flatMap(this::setDefaultValues)
                .flatMap(incidentRepository::save)
                .map(this::mapToDTO)
                .doOnSuccess(result -> log.info("Incidente creado exitosamente: {}", result.getIncidentCode()))
                .doOnError(error -> log.error("Error al crear incidente: {}", error.getMessage()));
    }

    /**
     * Valida las reglas de negocio para la creación de incidentes.
     */
    private Mono<IncidentCreateDTO> validateBusinessRules(IncidentCreateDTO createDTO) {
        log.debug("Validando reglas de negocio para incidente: {}", createDTO.getIncidentCode());
        
        // Validar campos requeridos
        if (createDTO.getIncidentCode() == null || createDTO.getIncidentCode().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("El código del incidente es obligatorio"));
        }
        
        if (createDTO.getOrganizationId() == null || createDTO.getOrganizationId().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("El ID de la organización es obligatorio"));
        }
        
        if (createDTO.getIncidentTypeId() == null || createDTO.getIncidentTypeId().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("El tipo de incidente es obligatorio"));
        }
        
        if (createDTO.getTitle() == null || createDTO.getTitle().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("El título del incidente es obligatorio"));
        }
        
        if (createDTO.getDescription() == null || createDTO.getDescription().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("La descripción del incidente es obligatoria"));
        }
        
        if (createDTO.getReportedByUserId() == null || createDTO.getReportedByUserId().trim().isEmpty()) {
            return Mono.error(new DatosInvalidosException("El ID del usuario que reporta es obligatorio"));
        }

        // Validar que el código de incidente sea único
        return incidentRepository.findByIncidentCode(createDTO.getIncidentCode())
                .hasElement()
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DatosInvalidosException(
                            "Ya existe un incidente con el código: " + createDTO.getIncidentCode()));
                    }
                    return Mono.just(createDTO);
                });
    }

    /**
     * Mapea el DTO de creación a la entidad del dominio.
     */
    private Mono<Incident> mapToEntity(IncidentCreateDTO createDTO) {
        log.debug("Mapeando DTO a entidad para incidente: {}", createDTO.getIncidentCode());
        
        Incident incident = new Incident();
        incident.setIncidentCode(createDTO.getIncidentCode());
        incident.setOrganizationId(createDTO.getOrganizationId());
        incident.setIncidentTypeId(createDTO.getIncidentTypeId());
        incident.setIncidentCategory(createDTO.getIncidentCategory());
        incident.setZoneId(createDTO.getZoneId());
        incident.setTitle(createDTO.getTitle());
        incident.setDescription(createDTO.getDescription());
        incident.setSeverity(createDTO.getSeverity());
        incident.setAffectedBoxesCount(createDTO.getAffectedBoxesCount());
        incident.setReportedByUserId(createDTO.getReportedByUserId());
        incident.setAssignedToUserId(createDTO.getAssignedToUserId());
        incident.setResolutionNotes(createDTO.getResolutionNotes());
        
        return Mono.just(incident);
    }

    /**
     * Establece valores por defecto según las reglas de negocio.
     */
    private Mono<Incident> setDefaultValues(Incident incident) {
        log.debug("Estableciendo valores por defecto para incidente: {}", incident.getIncidentCode());
        
        // Fecha de incidente por defecto es la actual
        if (incident.getIncidentDate() == null) {
            incident.setIncidentDate(Instant.now());
        }
        
        // Estado inicial siempre es REPORTED
        incident.setStatus("REPORTED");
        
        // Un incidente nuevo nunca está resuelto
        incident.setResolved(false);
        
        // Estado del registro activo por defecto
        incident.setRecordStatus("ACTIVE");
        
        // Severidad por defecto si no se especifica
        if (incident.getSeverity() == null || incident.getSeverity().trim().isEmpty()) {
            incident.setSeverity("MEDIUM");
        }
        
        // Categoría por defecto si no se especifica
        if (incident.getIncidentCategory() == null || incident.getIncidentCategory().trim().isEmpty()) {
            incident.setIncidentCategory("GENERAL");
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
