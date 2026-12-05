@echo off
echo Deteniendo microservicios en puertos 8080-8088...
for /L %%P in (8080,1,8088) do (
    for /f "tokens=5" %%A in ('netstat -aon ^| findstr :%%P ^| findstr LISTENING') do (
        taskkill /F /PID %%A >nul 2>&1
    )
)
echo Todos los puertos liberados.
pause
