# POC de Microservicios con Dapr + Spring Boot + Docker

## 📌 Descripción General

Este proyecto implementa un **Proof of Concept (POC)** utilizando **microservicios con Spring Boot**, ejecutados dentro de un entorno **Docker** y orquestados mediante **Dapr (Distributed Application Runtime)**.

El objetivo de este POC es demostrar:

- **Comunicación síncrona** entre microservicios utilizando *Service Invocation*.
- **Procesamiento asíncrono** mediante *Pub/Sub* con Redis como broker.
- Un modelo híbrido ideal que combina velocidad de respuesta (sync) con flujos desacoplados (async).

---

## 🏗️ Arquitectura General

### Microservicios:

| Servicio | Tipo | Función |
|---------|------|---------|
| `orders-service` | Síncrono | Recibe órdenes y ejecuta el flujo core del negocio. |
| `payments-service` | Síncrono | Procesa pagos y valida que la orden sea cobrada. |
| `notifications-service` | Asíncrono | Escucha eventos y envía notificaciones. |

### Componentes Dapr:

- **Service Invocation** – llamadas directas entre microservicios.
- **Pub/Sub** – publicación y suscripción a eventos.
- **StateStore** – persistencia opcional (key/value).
- **Placement** – descubrimiento automático de sidecars.
- **Scheduler** – tareas programadas y reintentos.

### Backend Pub/Sub:
- **Redis** como message broker.

---

## 🔄 Flujo del Sistema

### 1️⃣ Flujo Síncrono: `orders → payments`

1. Un cliente envía un `POST /orders`.
2. `orders-service` llama a `payments-service` mediante Dapr:
```
POST /v1.0/invoke/payments-service/method/api/payments/charge/{id}
```
3. Payments procesa el pago y responde inmediatamente.

➡ El cliente recibe respuesta rápida e inmediata.  
➡ Este flujo es **100% síncrono**.

---

### 2️⃣ Flujo Asíncrono: Evento `payment.completed`

Al completarse un pago:

1. `orders-service` publica un evento:
```
POST /v1.0/publish/messagebus/payment.completed
```
2. Redis almacena y distribuye el evento.
3. `notifications-service` —suscrito al tópico— recibe el evento:
```java
@Topic(name = "payment.completed", pubsubName = "messagebus")
```
4. El servicio procesa la notificación.

➡ El proceso continúa aunque notifications falle o esté apagado.  
➡ El flujo de pago NO se detiene.  
➡ Este flujo es **100% asíncrono**.

---

## 🚀 Demostrando Asincronía

### ✔ Apagar `notifications-service` y crear órdenes
El flujo sigue funcionando.  
Cuando el servicio regresa, consume los eventos pendientes.

### ✔ Ver logs del sidecar Dapr

Orders:
```
docker logs -f orders-dapr
```

Notifications:
```
docker logs -f notifications-dapr
```

### ✔ Ver tráfico Pub/Sub en Redis

```
docker exec -it redis redis-cli
SUBSCRIBE payment.completed
```

---

## 📦 Escalado Horizontal

Dapr maneja escalado de forma nativa mediante **sidecars independientes**.

### 🟦 Si escalas un servicio síncrono (payments-service):

```
docker compose up --scale payments-service=3
```

Dapr realiza:

- **Load Balancing automático** (round robin).
- Registro automático de instancias.
- Failover transparente.

### 🟩 Si escalas un servicio asíncrono (notifications-service):

```
docker compose up --scale notifications-service=3
```

Dapr usa el patrón:

🔹 **Competing consumers**  
Cada evento es entregado a **una sola instancia**, aumentando el throughput.

---

## 🛠️ Tecnologías

- Dapr (sidecar, pub/sub, service invocation)
- Spring Boot 3
- Java 17
- Redis 7
- Docker + Docker Compose
- Dapr Java SDK

---

## 📚 Conclusiones

Este POC demuestra un patrón moderno de arquitectura cloud-native:

- **Operaciones críticas** con comunicación síncrona.
- **Procesos desacoplados y resilientes** mediante eventos asíncronos.
- **Escalabilidad horizontal real** sin modificar el código.
- **Alta disponibilidad** gracias al aislamiento entre microservicios.

El proyecto sirve como base para arquitecturas más complejas o productivas utilizando Dapr.

