@echo off
cd /d "%~dp0"
java -Djavax.xml.accessExternalDTD=all -jar target/food-supervision-1.0.0.jar
pause
