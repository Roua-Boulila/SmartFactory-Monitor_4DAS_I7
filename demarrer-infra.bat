@echo off
rem Demarre Keycloak et Kafka. MySQL (XAMPP) et PostgreSQL doivent deja tourner.
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
set "KAFKA_HEAP_OPTS=-Xmx512M -Xms256M"
start "Keycloak" /D C:\keycloak-24.0.4\bin cmd /k kc.bat start-dev --import-realm --http-port=8180
start "Kafka" /D C:\kafka cmd /k bin\windows\kafka-server-start.bat config\kraft\server.properties
