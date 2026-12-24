# Publicar una versión

## La clave, una sola vez

Android solo actualiza una app si la versión nueva está firmada con la misma clave que la anterior. **Si se pierde la clave o su contraseña, no se puede volver a publicar una actualización:** habría que desinstalar la app para instalar la nueva. Conviene guardar una copia del archivo y la contraseña fuera de la computadora, y nunca en el repositorio.

1. Crear la clave. El comando pide una contraseña:

   ```bash
   keytool -genkeypair -keystore ~/lemonpie.jks -alias lemonpie -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=LemonPie"
   ```

2. Crear el archivo `keystore.properties` en la raíz del proyecto, que Git ignora:

   ```properties
   storeFile=/home/usuario/lemonpie.jks
   storePassword=la contraseña
   keyAlias=lemonpie
   ```

## Cada versión

1. En `app/build.gradle.kts`, subir `versionCode` en uno y cambiar `versionName`.
2. Correr las pruebas y compilar:

   ```bash
   ./gradlew testDebugUnitTest assembleRelease
   ```

3. Probar en un teléfono el APK que queda en `app/build/outputs/apk/release/app-release.apk`, instalándolo sobre la versión anterior.
4. Subirlo a GitHub con su número de versión:

   ```bash
   cp app/build/outputs/apk/release/app-release.apk LemonPie-1.0.apk
   gh release create v1.0 LemonPie-1.0.apk --title "LemonPie 1.0" --generate-notes
   ```

   Una beta lleva además `--prerelease`, para que GitHub no la muestre como la última versión.
