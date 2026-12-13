@echo off
cd /d "%~dp0"
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls -jar Matrix19.jar
