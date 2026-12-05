@rem Gradle wrapper startup batch script for CloudTune.
@rem Requires the `gradle` command on PATH.
@if "%DEBUG%"=="" @echo off
@setlocal
if defined gradlew_skip_dotnet goto skip_dotnet
:skip_dotnet
@if exist gradle.bat goto has_gradle
echo ERROR: 'gradle' command not found on PATH.>&2
exit /b 1
:has_gradle
gradle %*
