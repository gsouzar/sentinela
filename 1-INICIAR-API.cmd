@echo off
setlocal
cd /d "%~dp0"
set "JAVA_CMD=java"
if defined JAVA_HOME set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_HOME for /d %%D in ("%ProgramFiles%\Java\jdk-21*") do set "JAVA_CMD=%%D\bin\java.exe"
if not defined JAVA_HOME for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-21*") do set "JAVA_CMD=%%D\bin\java.exe"
if not defined JAVA_HOME for /d %%D in ("%~dp0..\..\work\toolchain\jdk-21*") do set "JAVA_CMD=%%D\bin\java.exe"
where node >nul 2>nul
if errorlevel 1 (
 echo Instale Node.js 24 LTS e Java 21. Veja README.md.
 pause
 exit /b 1
)
if not defined ENCRYPTION_KEY (
 node -e "const fs=require('fs'),c=require('crypto'),p=process.argv[1];fs.mkdirSync(require('path').dirname(p),{recursive:true});if(!fs.existsSync(p))fs.writeFileSync(p,c.randomBytes(32).toString('hex'));" "%~dp0.runtime\encryption.key"
 set /p ENCRYPTION_KEY=<"%~dp0.runtime\encryption.key"
)
set "DEMO_MODE=true"
echo API Sentinela: mantenha este terminal aberto. Ctrl+C encerra.
echo Modo demonstracao: base sintetica .test habilitada.
cd services\api
"%JAVA_CMD%" -version >nul 2>nul
if errorlevel 1 (
 echo Java 21 nao encontrado. Instale o JDK 21 e confira JAVA_HOME. Veja README.md.
 pause
 exit /b 1
)
set "API_JAR=..\..\dist\sentinela-api.jar"
if not exist "%API_JAR%" (
 echo JAR nao encontrado. Compilando a API a partir do codigo-fonte...
 call mvnw.cmd -DskipTests package
 if errorlevel 1 (
  echo Falha na compilacao da API. Confira Java 21 e a conexao com a internet.
  pause
  exit /b 1
 )
 set "API_JAR=target\sentinela-api-1.0.0.jar"
)
if not exist "%API_JAR%" (
 echo JAR da API nao encontrado apos a compilacao.
 pause
 exit /b 1
)
"%JAVA_CMD%" -jar "%API_JAR%" --server.address=127.0.0.1
pause
