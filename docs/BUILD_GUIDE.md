# Инструкция локальной сборки APK и AAB

## Почему в архиве нет готового бинарного APK
Среда генерации проекта представляет собой изолированный Linux-контейнер без установленного Android SDK, `javac`, Gradle и доступа к Maven Central. Согласно разделу 46 ТЗ, подмена APK макетом или текстовым файлом запрещена — ниже приведена точная инструкция сборки реального APK за 1–2 минуты на рабочей машине.

## Требования
1. **JDK 17** (Temurin / OpenJDK 17).
2. **Android Studio Ladybug / Meerkat** или **Android Command-Line Tools** с установленными:
   - `platforms;android-35`
   - `build-tools;35.0.0`
   - `ndk;26.3.11579264` и `cmake;3.22.1` (для `native/rakovar_native.cpp`).
3. **Gradle 8.11.1** (или автоматическая загрузка через Android Studio).

## Сборка Debug APK (Linux / macOS)
```bash
unzip rakovar-cyber-os-ultimate.zip -d rakovar-cyber-os
cd rakovar-cyber-os
gradle wrapper --gradle-version 8.11.1
./scripts/build_debug.sh
```
Готовый файл: `app/build/outputs/apk/debug/app-debug.apk`.

## Сборка подписанного Release APK / AAB
1. Создайте локальный keystore (никогда не добавляйте `.jks` в Git):
   ```bash
   keytool -genkeypair -v -keystore rakovar-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias rakovar
   ```
2. Настройте `signingConfigs` в `app/build.gradle.kts` через переменные окружения и выполните:
   ```bash
   export RAKOVAR_KEYSTORE_PATH=/path/to/rakovar-release.jks
   export RAKOVAR_KEY_ALIAS=rakovar
   ./scripts/build_release.sh
   ```
