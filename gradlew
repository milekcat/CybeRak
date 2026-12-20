#!/bin/sh
# Gradle wrapper bootstrap script for RAKOVAR CYBER OS
set -e
if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi
if [ -f "gradle/wrapper/gradle-wrapper.jar" ]; then
    exec java -Xmx64m -Xms64m -jar gradle/wrapper/gradle-wrapper.jar "$@"
fi
echo "ERROR: Neither system 'gradle' nor 'gradle/wrapper/gradle-wrapper.jar' found."
echo "Run 'gradle wrapper --gradle-version 8.11.1' or open the project in Android Studio."
exit 1
