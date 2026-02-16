# 📂 Microservicio Consumidor: Generador de Reportes

Este servicio se encarga de la auditoría física del sistema. Escucha los cambios de horarios desde RabbitMQ y genera archivos de respaldo en el servidor.

## 📌 Funcionalidad Base
* **Rol:** Consumidor (Listener).
* **Entrada:** Lee mensajes de la cola `cola-horarios`.
* **Salida:** Genera archivos `.json` en la carpeta `/reportes_horarios`.
* **Lógica:** Cada mensaje recibido se serializa y se guarda con un timestamp único.

## 🛠️ Stack Tecnológico
* **Java 17 & Spring Boot**
* **Librería Jackson:** Para convertir Objetos Java a archivos JSON.