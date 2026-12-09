@echo off
rem =====================================================================
rem  Lance aide-don-service en local (sans Keycloak / RabbitMQ / Eureka)
rem  - utilise PostgreSQL si le port 5432 répond, sinon H2 en mémoire
rem  - journal : run-log.txt (à côté de ce fichier)
rem =====================================================================
setlocal
cd /d "%~dp0"
set "LOG=%~dp0run-log.txt"
echo ==== RUN %date% %time% > "%LOG%"

rem ---- Java ----
if not defined JAVA_HOME (
  for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do if exist "%%D\jbr\bin\java.exe" set "JAVA_HOME=%%D\jbr"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
echo JAVA_HOME=%JAVA_HOME% >> "%LOG%"
java -version >> "%LOG%" 2>&1

rem ---- Maven ----
set "MVN="
for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do if not defined MVN set "MVN=%%M"
if not defined MVN (
  for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do if exist "%%D\plugins\maven\lib\maven3\bin\mvn.cmd" set "MVN=%%D\plugins\maven\lib\maven3\bin\mvn.cmd"
)
echo MVN=%MVN% >> "%LOG%"
where mvn >> "%LOG%" 2>&1
echo ==== MVN -v >> "%LOG%"
call "%MVN%" -v >> "%LOG%" 2>&1
echo MVNV_EXIT=%ERRORLEVEL% >> "%LOG%"
if not defined MVN (
  echo ERREUR : Maven introuvable >> "%LOG%"
  echo Maven introuvable. & pause & exit /b 1
)

rem ---- Base de données ----
set "PROFILE=h2"
netstat -an | findstr "LISTENING" | findstr ":5432 " >nul && set "PROFILE=default"
echo PROFIL BD=%PROFILE% >> "%LOG%"

set "ARGS=--sosi.security.enabled=false --sosi.messaging.enabled=false --eureka.client.enabled=false --spring.cloud.config.enabled=false"
if "%PROFILE%"=="h2" set "ARGS=%ARGS% --spring.profiles.active=h2"

echo.
echo  Compilation + tests puis demarrage... (voir run-log.txt)
echo  Quand c'est pret : http://localhost:8084/swagger-ui.html
echo.

echo ==== MVN TEST >> "%LOG%"
call "%MVN%" -B test >> "%LOG%" 2>&1
echo TEST_EXIT=%ERRORLEVEL% >> "%LOG%"

echo ==== MVN SPRING-BOOT:RUN >> "%LOG%"
call "%MVN%" -B spring-boot:run "-Dspring-boot.run.arguments=%ARGS%" >> "%LOG%" 2>&1
echo RUN_EXIT=%ERRORLEVEL% >> "%LOG%"
pause
