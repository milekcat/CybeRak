@echo off
echo [RAKOVAR] Building Debug APK...
call gradlew.bat :app:assembleDebug :app:testDebugUnitTest
if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
echo [RAKOVAR] Debug APK: app\build\outputs\apk\debug\app-debug.apk
