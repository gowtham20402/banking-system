@ECHO OFF

REM Minimal Maven Wrapper script for Windows.
REM Downloads the Maven Wrapper JAR automatically if not present.

SET BASE_DIR=%~dp0
SET WRAPPER_DIR=%BASE_DIR%\.mvn\wrapper
SET JAR=%WRAPPER_DIR%\maven-wrapper.jar
SET PROPS=%WRAPPER_DIR%\maven-wrapper.properties

IF NOT EXIST "%PROPS%" (
  ECHO Missing %PROPS%
  EXIT /B 1
)

FOR /F "usebackq tokens=1,* delims==" %%A IN ("%PROPS%") DO (
  IF "%%A"=="wrapperUrl" SET WRAPPER_URL=%%B
)

IF "%WRAPPER_URL%"=="" (
  SET WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar
)

IF NOT EXIST "%WRAPPER_DIR%" MKDIR "%WRAPPER_DIR%"

IF NOT EXIST "%JAR%" (
  ECHO Downloading Maven Wrapper JAR...
  powershell -NoProfile -Command "(New-Object Net.WebClient).DownloadFile('%WRAPPER_URL%','%JAR%')" || EXIT /B 1
)

java -Dmaven.multiModuleProjectDirectory="%BASE_DIR%" -classpath "%JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
