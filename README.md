# Diseño Urbano - API

Backend hecho con **Spring Boot, MySQL y JWT** para el Portal de Proyectos del caso Diseño Urbano (DSY1104 - Desarrollo Fullstack II).

## Arquitectura

Un API Gateway y 8 microservicios. Es el mismo proyecto Spring Boot levantado 9 veces, cada vez con un perfil distinto.

| Servicio | Puerto | Perfil |
|---|---|---|
| API Gateway | 8080 | gateway |
| Autenticación | 8081 | auth |
| Usuarios | 8082 | usuarios |
| Proyectos | 8083 | proyectos |
| Entregables | 8084 | entregables |
| Ventas (pagos) | 8085 | ventas |
| Contabilidad | 8086 | contabilidad |
| Auditoría | 8087 | auditoria |
| Notificaciones | 8088 | notificaciones |

El frontend solo habla con el Gateway, y usa sinónimos en vez de los nombres reales de los microservicios:

| Sinónimo (Gateway) | Microservicio real |
|---|---|
| `/api/v1/acceso` | `localhost:8081/api/v1/auth` |
| `/api/v1/cuentas` | `localhost:8082/api/v1/usuarios` |
| `/api/v1/obras` | `localhost:8083/api/v1/proyectos` |
| `/api/v1/avances` | `localhost:8084/api/v1/entregables` |
| `/api/v1/adelantos` | `localhost:8085/api/v1/pagos` |
| `/api/v1/libro` | `localhost:8086/api/contabilidad` |
| `/api/v1/bitacora` | `localhost:8087/api/auditoria` |
| `/api/v1/avisos` | `localhost:8088/api/notificaciones` |

## Cómo ejecutarlo

Necesita Java 17 o más y MySQL encendido. La base de datos se crea sola.

| Iniciar todo | Detener todo |
|---|---|
| `arrancar_todo.bat` | `detener_todo.bat` |

El Gateway queda en `http://localhost:8080`. El estado de cada microservicio se ve en `http://localhost:8080/api/health`.

Cada microservicio tiene su Swagger, por ejemplo el de proyectos en `http://localhost:8083/swagger-ui.html`.

## Comandos

| Comando | Qué hace |
|---|---|
| `.\mvnw.cmd test` | Ejecuta las pruebas y el reporte JaCoCo (`target/site/jacoco/index.html`) |
| `.\mvnw.cmd spring-boot:run` | Inicia todo en un solo proceso (sin Gateway), útil para ver todos los endpoints en un Swagger |

## Usuarios de prueba

Contraseña de todos: **duoc123**

| Correo | Rol |
|---|---|
| admin@disenourbano.cl | ADMIN |
| cliente@disenourbano.cl | CLIENTE |
| arquitecto@disenourbano.cl | ARQUITECTO |
| coordinador@disenourbano.cl | COORDINADOR |
| disenador@disenourbano.cl | DISENADOR |
| ingeniero@disenourbano.cl | INGENIERO |

## Equipo

- Ian Villalobos
- Emanuel Castillo
- Daniel Alday
