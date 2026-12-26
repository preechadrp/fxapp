@echo off
rem Starts fxapp without a console window.
rem Uses JAVA_HOME if it is set, otherwise javaw from PATH. Java 21 or newer is required.
cd /d "%~dp0"
if defined JAVA_HOME (
    start "" "%JAVA_HOME%\bin\javaw.exe" -jar fxapp.jar
) else (
    start "" javaw -jar fxapp.jar
)
