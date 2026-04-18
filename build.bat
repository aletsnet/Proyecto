@echo off
cd /d "%~dp0"

echo Descargando SQLite JDBC...
if not exist "lib\sqlite-jdbc-3.45.1.0.jar" (
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar' -OutFile 'lib\sqlite-jdbc-3.45.1.0.jar'"
)

echo Descargando SLF4J...
if not exist "lib\slf4j-api.jar" (
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar' -OutFile 'lib\slf4j-api.jar'"
)
if not exist "lib\slf4j-simple.jar" (
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar' -OutFile 'lib\slf4j-simple.jar'"
)

echo Compilando...
if not exist "out" mkdir out
chcp 65001 >nul
javac -encoding UTF-8 -d out -sourcepath src -cp "lib\*" src\Main.java src\modelo\*.java src\dao\*.java src\util\*.java src\vista\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilacion exitosa!
    echo.
    echo Para ejecutar la app:
    echo   java -cp out;lib\* Main
    echo.
) else (
    echo Error de compilacion
)
pause