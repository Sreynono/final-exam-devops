@echo off
echo ========================================
echo ID Card Generator - Auto-Detect Java 17
echo ========================================
echo.

REM Try to find Java 17
set JAVA17_PATH=

for /d %%i in ("C:\Program Files\Java\jdk-17*") do (
    if exist "%%i\bin\java.exe" (
        set JAVA17_PATH=%%i
        goto :found_java
    )
)

for /d %%i in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do (
    if exist "%%i\bin\java.exe" (
        set JAVA17_PATH=%%i
        goto :found_java
    )
)

for /d %%i in ("C:\Program Files\Amazon Corretto\jdk17*") do (
    if exist "%%i\bin\java.exe" (
        set JAVA17_PATH=%%i
        goto :found_java
    )
)

:found_java
if "%JAVA17_PATH%"=="" (
    echo ERROR: Java 17 not found!
    echo.
    echo Please install Java 17 from:
    echo https://adoptium.net/temurin/releases/?version=17
    echo.
    pause
    exit /b 1
)

echo Found Java 17 at: %JAVA17_PATH%
echo.

set JAVA_HOME=%JAVA17_PATH%
set PATH=%JAVA_HOME%\bin;%PATH%

echo Current Java Version:
java -version
echo.

echo Cleaning and building...
mvn clean compile

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo.
echo Starting application...
mvn spring-boot:run
pause