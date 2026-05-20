@REM -------------------------------------------------------------------------
@REM Maven Wrapper (Windows) - minimal launcher
@REM Requires Java on PATH. Downloads Maven via wrapper if needed.
@REM -------------------------------------------------------------------------
@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"

set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"

if not exist "%WRAPPER_JAR%" (
  echo Maven Wrapper JAR not found: "%WRAPPER_JAR%"
  exit /b 1
)

set "JAVA_EXE=java"
where java >nul 2>nul
if errorlevel 1 (
  echo Java not found on PATH. Install JDK 17+ and retry.
  exit /b 1
)

"%JAVA_EXE%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*

endlocal
exit /b %ERRORLEVEL%
