# 🚀 POC Dapr + Spring Boot Microservices

Este es un Proof of Concept (POC) que demonstra la integración entre **Dapr** y **Spring Boot** para crear una arquitectura de microservicios.

## 🏗️ Arquitectura

El proyecto incluye tres microservicios:

- **📦 Orders Service** (Puerto 8080) - Gestión de órdenes
- **💳 Payments Service** (Puerto 8081) - Procesamiento de pagos  
- **📧 Notification Service** (Puerto 8082) - Sistema de notificaciones

### 🔄 Comunicación entre servicios

Los servicios se comunican a través de **Dapr sidecars** usando el patrón de **service invocation**.

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│  Orders Service │◄──►│  Payments Service│◄──►│ Notification Service│
│     :8080       │    │      :8081       │    │       :8082         │
└─────────────────┘    └──────────────────┘    └─────────────────────┘
         │                        │                         │
         ▼                        ▼                         ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│   Orders Dapr   │    │   Payments Dapr  │    │  Notification Dapr  │
│   Sidecar       │    │    Sidecar       │    │     Sidecar         │
└─────────────────┘    └──────────────────┘    └─────────────────────┘
```

## 🛠️ Tecnologías

- **Java 21**
- **Spring Boot 3.2.5** (Orders) / **3.5.7** (Payments/Notifications)
- **Maven** (Orders/Notifications) / **Gradle** (Payments)
- **Docker & Docker Compose**
- **Dapr 1.16.2**
- **Redis** (State Store & Pub/Sub)

## 🚀 Inicio Rápido

### Prerrequisitos
- Docker y Docker Compose
- Java 21 (para desarrollo local)

### 1. Construir las imágenes
```bash
docker compose build
```

### 2. Levantar todos los servicios
```bash
docker compose up -d
```

### 3. Verificar que estén funcionando
```bash
# Orders Service
curl http://localhost:8080/api/health

# Payments Service  
curl http://localhost:8081/actuator/health

# Notification Service
curl http://localhost:8082/actuator/health
```

## 🧪 Pruebas

### Crear una orden (con integración completa)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "id": "order-123",
    "amount": 299.99,
    "description": "Laptop Dell XPS",
    "customer": "Juan Pérez"
  }'
```

### Procesar un pago directamente
```bash
curl -X POST http://localhost:8081/api/payments/charge/order-456 \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150.00,
    "description": "Pago directo"
  }'
```

## 📁 Estructura del Proyecto

```
poc-dapr-spring/
├── docker-compose.yml              # Configuración Docker Compose
├── components/                     # Componentes Dapr
│   ├── dapr-config.yaml
│   ├── pubsub-redis.yaml
│   └── state-redis.yaml
├── configuration/                  # Configuraciones Dapr
├── poc-dapr-spring-oders/         # Servicio Orders (Maven)
├── poc-dapr-spring-payments/      # Servicio Payments (Gradle)
└── notification-service/          # Servicio Notifications (Maven)
```

## 🐳 Servicios Docker

| Servicio | Imagen | Puerto Host | Puerto Interno |
|----------|--------|-------------|----------------|
| orders-service | poc-dapr-spring-orders-service | 8080 | 8081 |
| payments-service | poc-dapr-spring-payments-service | 8081 | 8080 |
| notification-service | poc-dapr-spring-notification-service | 8082 | 8080 |
| redis | redis:7-alpine | 6379 | 6379 |
| dapr-placement | daprio/placement | 50006 | 50006 |
| dapr-scheduler | daprio/scheduler | 50007 | 50007 |

## 📊 Logs

```bash
# Ver logs de todos los servicios
docker compose logs -f

# Ver logs de un servicio específico
docker compose logs -f orders-service
docker compose logs -f payments-service
docker compose logs -f notification-service

# Ver logs de Dapr sidecars
docker compose logs -f orders-dapr
docker compose logs -f payments-dapr
```

## 🔧 Desarrollo

### Compilar localmente

**Orders Service (Maven):**
```bash
cd poc-dapr-spring-oders
./mvnw clean compile
```

**Payments Service (Gradle):**
```bash
cd poc-dapr-spring-payments  
./gradlew build
```

**Notification Service (Maven):**
```bash
cd notification-service
./mvnw clean compile
```

## 🎯 Características Implementadas

- ✅ **Service Invocation** - Comunicación directa entre servicios
- ✅ **Health Checks** - Endpoints de verificación de salud
- ✅ **Docker Compose** - Orquestación completa
- ✅ **Dapr Integration** - Sidecars configurados
- ✅ **Redis State Store** - Almacenamiento de estado
- ✅ **Error Handling** - Manejo de errores en comunicación

## 🚧 Próximas Mejoras

- [ ] Pub/Sub para notificaciones asíncronas
- [ ] Circuit Breaker patterns
- [ ] Distributed tracing
- [ ] Configuration management
- [ ] Secret management
- [ ] API Gateway integration

## 📝 Notas

Este POC demuestra las capacidades básicas de Dapr con Spring Boot. En un entorno de producción, se recomienda:

- Usar Kubernetes en lugar de Docker Compose
- Implementar observabilidad completa
- Configurar security policies
- Usar service mesh para networking avanzado

## 🤝 Contribución

1. Fork el proyecto
2. Crea tu feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push al branch (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

---

**Desarrollado con ❤️ usando Dapr + Spring Boot**
