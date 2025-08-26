# Microservicio de Gestión de Incidentes - Documentación Técnica

## 🎯 Caso de Uso y Funcionalidades Implementadas

### Descripción del Microservicio
El microservicio de gestión de incidencias está diseñado para manejar el ciclo completo de vida de incidentes en una organización, desde su reporte inicial hasta su resolución final. Implementa una arquitectura limpia con patrones de diseño robustos y alta cobertura de pruebas.

### 📋 Funcionalidades Principales

#### 1. **Gestión del Ciclo de Vida de Incidentes**
- **Creación de Incidentes**: Registro de nuevos incidentes con validación completa
- **Actualización**: Modificación de incidentes existentes con reglas de negocio
- **Resolución**: Proceso controlado para marcar incidentes como resueltos
- **Eliminación Lógica**: Desactivación de incidentes manteniendo historial
- **Restauración**: Reactivación de incidentes previamente eliminados

#### 2. **Consultas Especializadas**
- **Por Organización**: Filtrado de incidentes por entidad organizacional
- **Por Severidad**: Búsqueda por nivel de criticidad (HIGH, MEDIUM, LOW)
- **Por Estado**: Consulta por status del incidente (REPORTED, IN_PROGRESS, RESOLVED)
- **Por Usuario Asignado**: Incidentes pendientes de un técnico específico
- **Por Usuario Resolutor**: Historial de incidentes resueltos por usuario
- **Críticos Activos**: Vista especializada para incidentes de alta prioridad

#### 3. **Validaciones y Reglas de Negocio**

##### Validaciones de Creación:
- ✅ Código de incidente único y obligatorio
- ✅ Organización válida y existente
- ✅ Tipo de incidente requerido
- ✅ Título y descripción obligatorios
- ✅ Usuario reportador identificado

##### Reglas de Resolución:
- ✅ Solo incidentes activos pueden resolverse
- ✅ Incidentes resueltos no pueden volver a resolverse
- ✅ Notas de resolución obligatorias
- ✅ Usuario resolutor debe estar identificado

##### Reglas de Actualización:
- ✅ Campos inmutables protegidos (código, organización, reportador)
- ✅ Restricciones especiales para incidentes resueltos
- ✅ Validación de transiciones de estado

### 🏗️ Arquitectura Implementada

#### **Arquitectura Limpia (Clean Architecture)**
```
┌─────────────────────────────────────────┐
│              Controllers                │ ← Capa de Presentación
├─────────────────────────────────────────┤
│            Application Services         │ ← Capa de Aplicación
├─────────────────────────────────────────┤
│              Use Cases                  │ ← Casos de Uso de Negocio
├─────────────────────────────────────────┤
│            Domain Models                │ ← Capa de Dominio
├─────────────────────────────────────────┤
│          Infrastructure                 │ ← Capa de Infraestructura
└─────────────────────────────────────────┘
```

#### **Casos de Uso Implementados**
1. **CreateIncidentUseCase**: Manejo completo de creación con validaciones
2. **ResolveIncidentUseCase**: Proceso de resolución con reglas específicas
3. **UpdateIncidentUseCase**: Actualización controlada con restricciones
4. **FindIncidentsUseCase**: Consultas especializadas con filtros de negocio

### 🔧 Tecnologías y Patrones

#### **Stack Tecnológico**
- **Framework**: Spring Boot 3.5.0 con WebFlux (Programación Reactiva)
- **Base de Datos**: MongoDB con Spring Data Reactive
- **Testing**: JUnit 5 + Mockito + Reactor Test
- **Documentación**: OpenAPI 3 (Swagger)
- **Logging**: SLF4J con Logback

#### **Patrones de Diseño**
- **Repository Pattern**: Abstracción de acceso a datos
- **Use Case Pattern**: Encapsulación de lógica de negocio
- **DTO Pattern**: Transferencia de datos entre capas
- **Exception Handling**: Manejo centralizado de errores
- **Reactive Programming**: Programación asíncrona no bloqueante

### 🧪 Cobertura de Pruebas

#### **Tipos de Pruebas Implementadas**

##### **1. Pruebas Unitarias (Unit Tests)**
- **CreateIncidentUseCaseTest**: 10 casos de prueba
  - Creación exitosa con datos válidos
  - Validación de campos requeridos (6 casos)
  - Validación de código único
  - Establecimiento de valores por defecto
  - Manejo de errores del repositorio

- **ResolveIncidentUseCaseTest**: 9 casos de prueba
  - Resolución exitosa
  - Validación de existencia del incidente
  - Validación de estado activo
  - Validación de no resolución previa
  - Validación de datos de resolución
  - Manejo de errores

##### **2. Pruebas de Integración (Integration Tests)**
- **IncidentRestTest**: 12 casos de prueba
  - Endpoints CRUD completos
  - Validación de códigos de respuesta HTTP
  - Serialización/deserialización JSON
  - Manejo de errores HTTP
  - Endpoints especializados

##### **3. Pruebas de Servicio (Service Tests)**
- **IncidentServiceTest**: 15 casos de prueba
  - Delegación correcta a casos de uso
  - Funcionalidades específicas del servicio
  - Conversión de DTOs
  - Operaciones de eliminación lógica

#### **Métricas de Cobertura Esperada**
- **Cobertura de Líneas**: > 95%
- **Cobertura de Ramas**: > 90%
- **Cobertura de Métodos**: > 98%

### 📚 Justificación de Datos y Campos

#### **Modelo de Datos del Incidente**

```java
public class Incident {
    private String id;                    // Identificador único MongoDB
    private String organizationId;        // Referencia a la organización
    private String incidentCode;          // Código único legible por humanos
    private String incidentTypeId;        // Tipo de incidente (categorización)
    private String incidentCategory;      // Categoría general (WATER, ELECTRICAL, etc.)
    private String zoneId;               // Zona geográfica afectada
    private Instant incidentDate;        // Fecha y hora del incidente
    private String title;                // Título descriptivo breve
    private String description;          // Descripción detallada
    private String severity;             // Severidad (HIGH, MEDIUM, LOW)
    private String status;               // Estado actual (REPORTED, IN_PROGRESS, RESOLVED)
    private Integer affectedBoxesCount;  // Número de equipos/cajas afectadas
    private String reportedByUserId;     // Usuario que reportó el incidente
    private String assignedToUserId;     // Técnico asignado para resolución
    private String resolvedByUserId;     // Usuario que resolvió el incidente
    private Boolean resolved;            // Bandera de resolución
    private String resolutionNotes;      // Notas de resolución
    private String recordStatus;         // Estado del registro (ACTIVE, INACTIVE)
}
```

#### **Justificación de Campos**

1. **organizationId**: Permite multi-tenancy y segregación de datos por organización
2. **incidentCode**: Código legible para referencia externa (tickets, comunicaciones)
3. **incidentTypeId**: Clasificación técnica específica para estadísticas y routing
4. **incidentCategory**: Agrupación general para reportes y dashboards
5. **zoneId**: Geolocalización para optimización de recursos y técnicos
6. **severity**: Priorización automática y escalamiento
7. **affectedBoxesCount**: Métrica de impacto para priorización
8. **recordStatus**: Eliminación lógica para auditoría y cumplimiento

### 🚀 Endpoints API Disponibles

#### **CRUD Básico**
```
POST   /api/v1/incidents                    # Crear incidente
GET    /api/v1/incidents                    # Listar todos los incidentes activos
GET    /api/v1/incidents/{id}               # Obtener por ID
PUT    /api/v1/incidents/{id}               # Actualizar incidente
DELETE /api/v1/incidents/{id}               # Eliminar (lógicamente)
PATCH  /api/v1/incidents/{id}/restore       # Restaurar incidente eliminado
```

#### **Operaciones Especializadas**
```
PATCH  /api/v1/incidents/{id}/resolve       # Resolver incidente
PATCH  /api/v1/incidents/{id}/complete      # Completar campos faltantes
```

#### **Consultas por Criterios**
```
GET    /api/v1/incidents/organization/{id}  # Por organización
GET    /api/v1/incidents/type/{typeId}      # Por tipo de incidente
GET    /api/v1/incidents/severity/{level}   # Por severidad
GET    /api/v1/incidents/status/{status}    # Por estado
GET    /api/v1/incidents/assigned/{userId}  # Por usuario asignado
GET    /api/v1/incidents/resolved-by/{userId} # Por usuario resolutor
GET    /api/v1/incidents/category/{category}  # Por categoría
GET    /api/v1/incidents/zone/{zoneId}      # Por zona geográfica
```

#### **Utilidades**
```
GET    /api/v1/incidents/test               # Endpoint de prueba
GET    /api/v1/incidents/ping               # Health check
POST   /api/v1/incidents/validate-json     # Validación de formato JSON
```

### 🔍 Beneficios de la Implementación

#### **1. Mantenibilidad**
- Separación clara de responsabilidades
- Casos de uso bien definidos
- Código autodocumentado
- Pruebas exhaustivas

#### **2. Escalabilidad**
- Programación reactiva no bloqueante
- MongoDB para manejo de grandes volúmenes
- Arquitectura modular extensible

#### **3. Confiabilidad**
- Validaciones robustas en múltiples capas
- Manejo centralizado de errores
- Eliminación lógica para preservar datos
- Logs detallados para debugging

#### **4. Cumplimiento**
- Auditoría completa de cambios
- Preservación de historial
- Trazabilidad de acciones por usuario

### 📊 Métricas y Monitoreo

#### **Métricas de Negocio**
- Tiempo promedio de resolución por severidad
- Volumen de incidentes por organización/zona
- Eficiencia de técnicos (incidentes resueltos)
- Distribución por categorías e impacto

#### **Métricas Técnicas**
- Tiempo de respuesta de endpoints
- Throughput de creación/resolución
- Tasa de errores por operación
- Utilización de recursos

### 🔧 Configuración y Despliegue

#### **Variables de Entorno**
```yaml
SERVER_PORT: 8089                          # Puerto del servidor
MONGODB_URI: mongodb://...                 # Conexión a MongoDB
CORS_ALLOWED_ORIGINS: "*"                 # Configuración CORS
LOG_LEVEL: DEBUG                           # Nivel de logging
```

#### **Perfiles de Configuración**
- **development**: Logs detallados, validaciones relajadas
- **testing**: Base de datos en memoria, fixtures de prueba
- **production**: Logs optimizados, validaciones estrictas

Esta implementación proporciona una base sólida para la gestión de incidentes con alta calidad de código, cobertura de pruebas exhaustiva y arquitectura escalable.
