@echo off
title Hospital Central Universitario
cd /d "%~dp0"

rem ===== Buscar Java (JDK 17 o mas nuevo) =====
set "JAVA_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" if exist "%JAVA_HOME%\bin\server\jvm.dll" set "JAVA_BIN=%JAVA_HOME%\bin\"
if not defined JAVA_BIN for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*" "%ProgramFiles%\Java\jdk-*" "%ProgramFiles%\Microsoft\jdk-*") do if exist "%%D\bin\javac.exe" if exist "%%D\bin\server\jvm.dll" set "JAVA_BIN=%%D\bin\"

where javac >nul 2>nul
if not defined JAVA_BIN if errorlevel 1 (
    echo No se encontro un JDK. Instala Java 17 o mas nuevo, por ejemplo:
    echo     winget install EclipseAdoptium.Temurin.25.JDK
    pause
    exit /b 1
)

rem ===== Compilar =====
echo Compilando...
if exist out rmdir /s /q out
dir /s /b src\*.java > "%TEMP%\clinica-fuentes.txt"
"%JAVA_BIN%javac" -encoding UTF-8 -d out @"%TEMP%\clinica-fuentes.txt"
if errorlevel 1 (
    del "%TEMP%\clinica-fuentes.txt"
    echo.
    echo Hubo errores al compilar.
    pause
    exit /b 1
)
del "%TEMP%\clinica-fuentes.txt"

rem ===== Ejecutar =====
cls
echo ==========================================
echo   Sistema de Clinica - Proyecto MPOO
echo ==========================================
echo.
echo   Presiona ENTER para ver el menu.
echo.
"%JAVA_BIN%java" -cp out com.clinica.Main

echo.
echo El programa termino. Presiona cualquier tecla para cerrar...
pause >nul