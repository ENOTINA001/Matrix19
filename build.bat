@echo off
setlocal
cd /d "%~dp0"
if not defined PATH_TO_FX (
  echo Set PATH_TO_FX to JavaFX SDK lib directory first.
  exit /b 1
)
if not exist "%PATH_TO_FX%\javafx.controls.jar" exit /b 1
if not exist "lib\log4j-api.jar" exit /b 1
if not exist "lib\log4j-core.jar" exit /b 1
if not exist build mkdir build
javac -encoding UTF-8 --release 21 --module-path "%PATH_TO_FX%" --add-modules javafx.controls -cp "lib/*" -d build src\matrix\*.java
if errorlevel 1 exit /b 1
copy /y resources\log4j2.xml build\log4j2.xml >nul
>manifest.mf echo Manifest-Version: 1.0
>>manifest.mf echo Main-Class: matrix.Launcher
>>manifest.mf echo Class-Path: lib/log4j-api.jar lib/log4j-core.jar
>>manifest.mf echo.
jar --create --file Matrix19.jar --manifest manifest.mf -C build .
if errorlevel 1 exit /b 1
javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -private --module-path "%PATH_TO_FX%" --add-modules javafx.controls -classpath "lib/*" -d docs src\matrix\*.java
if errorlevel 1 exit /b 1
echo Build and JavaDoc complete.
