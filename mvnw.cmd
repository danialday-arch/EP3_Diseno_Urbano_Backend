@echo off
setlocal
set "MAVEN_VERSION=3.9.9"
set "MAVEN_DIR=%USERPROFILE%\.m2\wrapper\apache-maven-%MAVEN_VERSION%"
if not exist "%MAVEN_DIR%\bin\mvn.cmd" (
  echo Descargando Maven %MAVEN_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; New-Item -ItemType Directory -Force -Path '%USERPROFILE%\.m2\wrapper' | Out-Null; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%TEMP%\maven-%MAVEN_VERSION%.zip'; Expand-Archive -Force '%TEMP%\maven-%MAVEN_VERSION%.zip' '%USERPROFILE%\.m2\wrapper'"
)
call "%MAVEN_DIR%\bin\mvn.cmd" %*
