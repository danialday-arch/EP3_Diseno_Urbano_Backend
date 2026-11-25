# Diseño Urbano - API

Backend hecho con **Spring Boot, MySQL y JWT** para el Portal de Proyectos del caso Diseño Urbano (DSY1104 - Desarrollo Fullstack II).

## Cómo ejecutarlo

Necesita Java 17 o más y MySQL encendido (XAMPP). La base de datos se crea sola.

```powershell
.\mvnw.cmd spring-boot:run
```

Queda en `http://localhost:8080`.

La documentación de la API (Swagger) está en `http://localhost:8080/swagger-ui.html`.

## Comandos

| Comando | Qué hace |
|---|---|
| `.\mvnw.cmd spring-boot:run` | Inicia el backend |
| `.\mvnw.cmd test` | Ejecuta las pruebas |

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

## Endpoints

| Ruta | Qué hace |
|---|---|
| `/api/v1/auth` | Iniciar sesión y renovar el token |
| `/api/v1/proyectos` | CRUD de proyectos |
| `/api/v1/entregables` | Subir y revisar entregables |
| `/api/v1/pagos` | Pago del adelanto |
| `/api/v1/usuarios` | Usuarios y clientes |

## Equipo

- Ian Villalobos
- Emanuel Castillo
- Daniel Alday
