package pe.edu.vallegrande.vg_ms_claims_incidents.infrastructure.repository;

import pe.edu.vallegrande.vg_ms_claims_incidents.domain.models.Incident;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface IncidentRepository extends ReactiveMongoRepository<Incident, String> {
    // Métodos básicos existentes
    Flux<Incident> findByOrganizationId(String organizationId);
    Flux<Incident> findByIncidentTypeId(String incidentTypeId);
    Flux<Incident> findBySeverity(String severity);
    Flux<Incident> findByResolved(Boolean resolved);
    Flux<Incident> findByStatus(String status);
    Flux<Incident> findByRecordStatus(String recordStatus);
    Flux<Incident> findByIncidentCategory(String incidentCategory);
    Flux<Incident> findByZoneId(String zoneId);
    Flux<Incident> findByAssignedToUserId(String assignedToUserId);
    Flux<Incident> findByResolvedByUserId(String resolvedByUserId);
    
    // Métodos adicionales para casos de uso específicos
    Mono<Incident> findByIncidentCode(String incidentCode);
    
    // Métodos compuestos para filtros más específicos
    Flux<Incident> findByOrganizationIdAndRecordStatus(String organizationId, String recordStatus);
    Flux<Incident> findBySeverityAndRecordStatus(String severity, String recordStatus);
    Flux<Incident> findByAssignedToUserIdAndResolvedAndRecordStatus(String assignedToUserId, Boolean resolved, String recordStatus);
    Flux<Incident> findBySeverityAndResolvedAndRecordStatus(String severity, Boolean resolved, String recordStatus);
    Flux<Incident> findByIncidentTypeIdAndOrganizationIdAndRecordStatus(String incidentTypeId, String organizationId, String recordStatus);
    Flux<Incident> findByResolvedByUserIdAndRecordStatus(String resolvedByUserId, String recordStatus);
}