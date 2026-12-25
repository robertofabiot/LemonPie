<p align="center">
  <img src="Docs/logo-rounded.png" alt="Logo de LemonPie" width="170">
</p>

<h1 align="center">LemonPie</h1>

<p align="center">
  <b>Qué toca hoy, con qué peso y cuántas repeticiones.</b><br>
  Una app de Android para entrenar con sobrecarga progresiva, sin nada que sobre.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/versi%C3%B3n-1.0%20beta-F2C230" alt="Versión 1.0 beta">
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0 o superior">
  <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.1">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/SQLite-Room-003B57?logo=sqlite&logoColor=white" alt="SQLite con Room">
</p>

<p align="center">
  <img src="Docs/capturas.png" alt="Cuatro pantallas: la rutina de hoy con sus pesos, una serie de 65 kg por 10 repeticiones, el descanso en 1:07 y un entrenamiento del historial" width="820">
</p>

## De qué trata

Para progresar en el gimnasio hay que recordar cuánto levantaste la última vez y decidir cuánto levantar hoy. LemonPie hace esa cuenta por ti: anotas cada serie y la próxima vez te dice el peso, elegido entre los que de verdad existen en tu gimnasio.

Todo se guarda en tu teléfono, y puedes exportarlo a un archivo. Si tienes activada la copia de seguridad de Android, también queda en tu cuenta de Google. No hay cuentas propias, gráficos, rachas ni insignias.

Se ve clara u oscura según el modo del teléfono.

## Cómo decide el peso

Al terminar cada serie anotas las repeticiones y cuántas te quedaban en reserva (RIR). Con el promedio de la sesión, el algoritmo Squeeze calcula la siguiente:

| La última vez | La próxima vez |
|---|---|
| Cumpliste el objetivo y te sobraba margen | Sube un 5 % |
| Cumpliste el objetivo al límite | Sube un 2,5 % |
| Te faltaron 1 o 2 repeticiones | Mantiene el peso |
| Te faltaron más de 2, al límite | Baja un 10 % |

Después lo lleva a un peso real. Si hiciste 8 de 8 con mancuernas de 20 kg, no te pide 20,5 kg: te pide las de 22,5 kg. Funciona igual para cualquier ejercicio que agregues, con barra, mancuernas, polea o máquina, y con pesos en kilos y libras a la vez. Si una polea no tiene números, cuentas placas.

La primera vez que haces un ejercicio, el peso lo eliges tú. Los que se hacen sin peso, como las dominadas, progresan en repeticiones.

## Descargar

Funciona en Android 7.0 o superior. Por ahora es una beta: ya hace todo lo que describe esta página, pero falta usarla en entrenamientos reales.

1. Baja el APK de la versión más reciente en [Releases](https://github.com/robertofabiot/LemonPie/releases).
2. Ábrelo en el teléfono. La primera vez, Android pide permiso para instalar apps desde ese origen.

Las versiones siguientes se instalan encima y conservan tus datos.

## Compilar

Requiere JDK 21 y el SDK de Android 36, con `ANDROID_HOME` apuntando a él. También se puede abrir directamente en Android Studio.

```bash
git clone https://github.com/robertofabiot/LemonPie.git
cd LemonPie
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk` y se instala como "LemonPie prueba", aparte de la app publicada. Para correr las pruebas, que no necesitan emulador:

```bash
./gradlew testDebugUnitTest
```

## Documentación

| Documento | Contenido |
|---|---|
| [Plan de cierre](Docs/PlanDeCierre.md) | Qué incluye la versión 1.0 y las decisiones tomadas. |
| [Algoritmo](Docs/LemonPieAlgorithm.md) | Cómo se calcula cada peso, con ejemplos. |
| [Base de datos](Docs/BaseDeDatos.md) | Tablas, relaciones y migraciones. |
| [Publicar](Docs/Publicar.md) | Cómo firmar y subir una versión nueva. |
| [Fases](Docs/FasesFuturas.md) | La idea original y qué cambió al construirla. |

<sub>LemonPie tiene licencia <a href="LICENSE">MIT</a>. Hecho con Kotlin, Jetpack Compose, Room y Hilt. Letra: <a href="https://github.com/usted/Albert-Sans">Albert Sans</a>, con licencia <a href="app/src/main/assets/licenses/AlbertSans-OFL.txt">OFL</a>.</sub>
