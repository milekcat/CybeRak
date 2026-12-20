@echo off
where gradle >nul 2>nul
if %ERRORLEVEL%==0 (
    gradle %*
    exit /b %ERRORLEVEL%
)
if exist gradle\wrapper\gradle-wrapper.jar (
    java -Xmx64m -Xms64m -jar gradle\wrapper\gradle-wrapper.jar %*
    exit /b %ERRORLEVEL%
)
echo ERROR: Neither system gradle nor gradle-wrapper.jar found.
echo Open project in Android Studio or run: gradle wrapper --gradle-version 8.11.1
exit /b 1
