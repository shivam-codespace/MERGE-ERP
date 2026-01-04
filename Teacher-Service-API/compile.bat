@echo off
echo Setting JAVA_HOME to Java 17...
set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

echo.
echo Java Version:
java -version

echo.
echo Compiling Teacher Service API...
mvn clean compile -DskipTests

echo.
echo Compilation complete!
pause
