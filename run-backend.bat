@echo off
echo Starting Expense Tracker Spring Boot Backend...
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Checking Java runtime:
java -version
echo.

if "%MONGODB_URI%"=="" (
    echo [NOTE] MONGODB_URI environment variable is not set.
    echo To connect to your live MongoDB Atlas database, run:
    echo   set MONGODB_URI=mongodb+srv://your_user:your_password@your_cluster.mongodb.net/expense_tracker?retryWrites=true^&w=majority
    echo before running this script.
    echo.
)

echo Launching Expense Backend Application on port 8080...
java -jar backend/build/libs/backend-0.0.1-SNAPSHOT.jar
