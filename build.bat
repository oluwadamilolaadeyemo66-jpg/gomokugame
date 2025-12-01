@echo off
REM Gomoku Game - Build and Run Script for Windows

echo ========================================
echo Gomoku Game - Build and Run Script
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven from https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

REM Parse command line arguments
if "%1"=="" goto menu
if "%1"=="compile" goto compile
if "%1"=="test" goto test
if "%1"=="run" goto run
if "%1"=="package" goto package
if "%1"=="clean" goto clean
if "%1"=="javadoc" goto javadoc
goto menu

:menu
echo Available commands:
echo.
echo 1. Compile      - Compile the project
echo 2. Test         - Run all tests
echo 3. Run          - Compile and run the application
echo 4. Package      - Create JAR file
echo 5. Clean        - Clean build artifacts
echo 6. JavaDoc      - Generate documentation
echo 7. Exit
echo.
set /p choice="Enter your choice (1-7): "

if "%choice%"=="1" goto compile
if "%choice%"=="2" goto test
if "%choice%"=="3" goto run
if "%choice%"=="4" goto package
if "%choice%"=="5" goto clean
if "%choice%"=="6" goto javadoc
if "%choice%"=="7" goto exit
goto menu

:compile
echo.
echo Compiling project...
call mvn clean compile
if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
) else (
    echo.
    echo Compilation failed!
)
echo.
pause
goto menu

:test
echo.
echo Running tests...
call mvn test
if %ERRORLEVEL% EQU 0 (
    echo.
    echo All tests passed!
) else (
    echo.
    echo Some tests failed!
)
echo.
pause
goto menu

:run
echo.
echo Compiling and running application...
call mvn compile
if %ERRORLEVEL% EQU 0 (
    echo.
    echo Starting Gomoku Game...
    echo.
    call mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
)
goto menu

:package
echo.
echo Packaging project...
call mvn clean package
if %ERRORLEVEL% EQU 0 (
    echo.
    echo Package created: target\gomoku-game-1.0.0.jar
    echo.
    echo To run: java -jar target\gomoku-game-1.0.0.jar
)
echo.
pause
goto menu

:clean
echo.
echo Cleaning project...
call mvn clean
echo.
echo Clean complete!
echo.
pause
goto menu

:javadoc
echo.
echo Generating JavaDoc...
call mvn javadoc:javadoc
if %ERRORLEVEL% EQU 0 (
    echo.
    echo JavaDoc generated at: target\site\apidocs\index.html
)
echo.
pause
goto menu

:exit
echo.
echo Goodbye!
exit /b 0
