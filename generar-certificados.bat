@echo off
title Generar certificados TLS 1.3

echo ==========================================
echo Generando certificados para TLS 1.3
echo ==========================================
echo.

rem Configurar la ruta del JDK de NetBeans
set "JAVA_HOME=C:\Program Files\Apache NetBeans\jdk"
set "KEYTOOL=%JAVA_HOME%\bin\keytool.exe"

rem Comprobar que keytool exista
if not exist "%KEYTOOL%" (
    echo ERROR: No se encontro keytool.
    echo Ruta comprobada:
    echo %KEYTOOL%
    pause
    exit /b 1
)

rem Comprobar la contraseña
if "%TLS_PASS%"=="" (
    echo ERROR: Debes definir la variable TLS_PASS.
    echo.
    echo Ejecuta primero:
    echo set TLS_PASS=changeit
    echo.
    pause
    exit /b 1
)

echo.
echo 1. Generando certificado y llave privada...

del /q servidor.p12 servidor.cer cliente-truststore.p12 2>nul

"%KEYTOOL%" -genkeypair -alias servidor -keyalg RSA -keysize 2048 -validity 365 -dname "CN=localhost, O=ITSON, C=MX" -ext "SAN=dns:localhost,ip:127.0.0.1" -keystore servidor.p12 -storetype PKCS12 -storepass "%TLS_PASS%"

if errorlevel 1 (
    echo.
    echo ERROR al generar el certificado.
    pause
    exit /b 1
)

echo.
echo 2. Exportando certificado publico...

"%KEYTOOL%" -exportcert -alias servidor -rfc -file servidor.cer -keystore servidor.p12 -storepass "%TLS_PASS%"

if errorlevel 1 (
    echo.
    echo ERROR al exportar el certificado.
    pause
    exit /b 1
)

echo.
echo 3. Creando truststore del cliente...

"%KEYTOOL%" -importcert -alias servidor -file servidor.cer -keystore cliente-truststore.p12 -storetype PKCS12 -storepass "%TLS_PASS%" -noprompt

if errorlevel 1 (
    echo.
    echo ERROR al importar el certificado.
    pause
    exit /b 1
)

echo.
echo ==========================================
echo Certificados generados correctamente.
echo ==========================================
echo.
echo Archivos creados:
echo - servidor.p12
echo - servidor.cer
echo - cliente-truststore.p12
echo.

pause
exit /b 1