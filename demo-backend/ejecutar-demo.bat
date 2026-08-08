@echo off
REM =============================================
REM  Lanzador - Demo Flujo MVC Spring Boot 3
REM  Levanta PostgreSQL + Redis (Docker) y arranca
REM  el backend en http://localhost:8080
REM =============================================
cd /d "%~dp0"

echo [1/3] Verificando Docker ...
docker info >nul 2>&1
if errorlevel 1 (
  echo   ERROR: Docker Desktop no esta corriendo.
  echo   Abra Docker Desktop y vuelva a ejecutar este archivo.
  pause
  exit /b 1
)

echo [2/3] Levantando PostgreSQL y Redis ...
docker compose up -d

echo [3/3] Arrancando el backend ...
echo   Cuando aparezca "Started DemoApplication" abra:
echo   http://localhost:8080/actuator/health
echo   (Presione Ctrl+C para detener el servidor)
echo.
call mvnw.cmd spring-boot:run

pause
