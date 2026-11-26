@echo off
cd /d C:\Users\ayala\smart-marina
docker compose up -d
start "port-service" cmd /k "cd /d C:\Users\ayala\smart-marina\port-service && .\mvnw.cmd spring-boot:run"
start "pedestal-service" cmd /k "cd /d C:\Users\ayala\smart-marina\pedestal-service && .\mvnw.cmd spring-boot:run"
start "consumption-service" cmd /k "cd /d C:\Users\ayala\smart-marina\consumption-service && .\mvnw.cmd spring-boot:run"
start "api-gateway" cmd /k "cd /d C:\Users\ayala\smart-marina\api-gateway && .\mvnw.cmd spring-boot:run"