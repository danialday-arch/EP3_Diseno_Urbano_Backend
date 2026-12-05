@echo off
title Arquitectura Microservicios - Diseno Urbano (Local)
echo Compilando JAR unico...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo Error al compilar. Revisa el log.
    pause
    exit /b 1
)

for %%J in (target\*.jar) do set JAR_FILE=%%J

echo Levantando 8 Microservicios + API Gateway (8080)...
start "MS-Auth (8081)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=auth
start "MS-Usuarios (8082)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=usuarios
start "MS-Proyectos (8083)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=proyectos
start "MS-Entregables (8084)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=entregables
start "MS-Ventas (8085)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=ventas
start "MS-Contabilidad (8086)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=contabilidad
start "MS-Auditoria (8087)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=auditoria
start "MS-Notificaciones (8088)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=notificaciones
timeout /t 4 /nobreak > nul
start "API-Gateway (8080)" cmd /k java -jar "%JAR_FILE%" --spring.profiles.active=gateway

echo Todo levantado! Gateway en http://localhost:8080
pause
