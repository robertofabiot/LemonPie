# Plan de cierre de LemonPie

Estado revisado el 2026-12-24 sobre el commit `d9d317a`. [FasesFuturas.md](FasesFuturas.md) describe la idea original; donde se contradigan, vale este documento.

## Qué es la versión 1.0

Una app simple y linda que responde tres cosas: qué toca hoy, con qué peso y cuántas repeticiones. El peso sale de lo que hiciste la vez pasada.

**Terminada** significa: APK firmado en GitHub Releases, con licencia MIT.

**Fuera de alcance:** servidores propios, cuentas, Google Play, comparaciones, gráficos, rachas, insignias, periodización y deloads programados.

## Estado por fase

| Fase | Estado | Hecho | Falta |
|---|---|---|---|
| 1. Perfiles e inventario | Lista | Crear, borrar y activar gimnasios; pesos en kg y lb; categorías | Nada |
| 2. Catálogo de ejercicios | Lista | Crear, editar y borrar ejercicios, con equipo y uno o dos lados | Nada |
| 3. Constructor de rutinas | Lista | Ejercicios, series, repeticiones, orden y días | Nada |
| 4. Motor y entrenamiento | Lista | Rutina del día, peso propuesto, pesos reales, descanso con aviso y retomar | Nada |
| 5. Historial y respaldo | Lista | Entrenamientos por mes, corregir y borrar series, exportar e importar | Nada |

## Decisiones cerradas

### Ejercicios y rutinas

- **Catálogo libre.** El usuario crea cualquier ejercicio. Al algoritmo no le importa cuál es: solo mira el equipo (barra, mancuerna, polea, máquina, peso corporal u otra categoría) y si es bilateral o unilateral.
- **Bilateral o unilateral es del ejercicio**, no del equipo como ahora.
- **Unilateral:** se anota una vez por serie, con las repeticiones del lado que hizo menos. Si ese número llega al objetivo, el otro lado también llegó.
- **Qué toca hoy:** cada rutina se asigna a uno o más días de la semana. Si se falta, ese entrenamiento se saltea. Siempre se puede elegir otra rutina a mano. Al terminar, Hoy lo dice y muestra cuál es la próxima.

### Registro de cada serie

- Peso, repeticiones y RIR con un toque: 0, 1, 2 o 3+.
- **Peso anotado:** barra = total (barra + discos); mancuernas = el peso de una.

### Peso de la próxima sesión

El resultado es el **promedio de repeticiones** de las series hechas con el peso de la primera serie. Hay margen si alguna de ellas terminó con RIR > 0.

| Resultado | Peso teórico | Peso real |
|---|---|---|
| Cumplió el objetivo, con margen | +5% | El primero disponible igual o mayor al teórico |
| Cumplió el objetivo, sin margen | +2,5% | El primero disponible igual o mayor al teórico |
| No cumplió, pero faltaron 2 o menos | Igual | El mismo |
| Faltaron más de 2, sin margen | −10% | El primero disponible igual o menor al teórico |
| Faltaron más de 2, con margen | Igual | El mismo |

- **Cumplir siempre sube el peso.** 8 de 8 con mancuernas de 20 kg pasa a 22,5 kg. El redondeo completo está en [LemonPieAlgorithm.md](LemonPieAlgorithm.md).
- Si ya se usa el peso más alto o más bajo del gimnasio, se mantiene.
- Si el peso a mantener no existe en el gimnasio activo, se usa el más cercano.
- Se parte del último registro del ejercicio en la misma rutina; si no hay, del último en cualquier rutina. Sin historial, el peso lo elige quien entrena.
- **La primera vez cuentan las series con el último peso**, y no con el primero: se está buscando el peso, y el bueno es el final.
- Si el gimnasio activo no tiene pesos de un equipo, se ofrecen de 2,5 en 2,5 kg, o de 5 en 5 lb.

### Durante la sesión

- **Serie fallida** (menos de la mitad del objetivo): la siguiente aparece con el peso inferior disponible y una línea que lo explica. Se puede volver al anterior.
- **Descanso:** un tiempo general en ajustes (90 segundos si no se cambia), ±30 segundos en el momento y vibración al terminar, aun con la pantalla apagada. Si la app no está a la vista, además avisa qué sigue.
- **Entrenamiento a medias:** se puede seguir hasta 12 horas después de empezado. Pasado ese tiempo empieza uno nuevo, y las series del anterior quedan en el historial.

### Historial

- Muestra los entrenamientos por mes y, en cada uno, los ejercicios con su peso, repeticiones y RIR. Nada más.
- **Tocar una serie la corrige.** La próxima propuesta ya usa el dato corregido.
- **Borrar una serie** pide confirmación. Si era la única, también se borra el entrenamiento.
- En un ejercicio sin peso, corregir también ajusta el objetivo que quedó en la rutina, salvo que se haya cambiado a mano o haya un entrenamiento posterior.

### Respaldo

- Un solo archivo `.json` con todos los datos, que se guarda donde se elija con el selector del sistema.
- **Importar reemplaza todo**, no mezcla. Antes de preguntar, la app comprueba que el archivo sea un respaldo sano, y después dice de cuándo es y cuántos entrenamientos trae.
- **Además, la copia automática de Android queda activada.** Si el teléfono la tiene encendida, guarda los datos en la cuenta de Google más o menos una vez por día, con Wi-Fi, y los recupera al reinstalar. No mantiene dos teléfonos al día entre sí y solo conserva la última copia, así que no reemplaza al archivo.

### Ejercicios sin peso

Si el promedio cumple el objetivo, la próxima vez pide una repetición más. Si no, repite el objetivo. El objetivo nuevo queda en la rutina, donde se puede cambiar. Con lastre se carga como otro ejercicio.

### Inventario y datos

- Varios gimnasios, con kg y lb. Se marca qué pesos existen, sin cantidades: se asume que hay discos suficientes.
- Un equipo tiene pesos fijos, se carga con discos o se cuenta por placas, si no tiene números. Se le puede cambiar el nombre y el tipo, y borrarlo si ningún ejercicio lo usa.
- Cada barra se carga con discos de su unidad. En gimnasios mixtos, dos pesos a menos de una libra cuentan como el mismo al bajar por una serie fallida.
- Borrar una rutina o un ejercicio con historial lo archiva; los entrenamientos se conservan.

### Diseño

**Hiperminimalista**, con los colores del [logo](logo.png). Los [dibujos aprobados](https://claude.ai/artifact/MGkUNF3pqZtD7aXT8D7WCJ) son la referencia para las pantallas que faltan.

- **Una sola cosa importante por pantalla.** Sin tarjetas, contornos, líneas, sombras ni íconos decorativos.
- **Cuatro colores:** el fondo, tinta y tinta suave para el texto, y amarillo solo en lo que se toca o está elegido. El amarillo nunca va en textos, porque sobre crema no se lee. Lo escrito sobre él es siempre oscuro.
- **Una letra, Albert Sans, en cuatro tamaños:** 120 para números, 34 para títulos, 21 para elementos y 17 para el resto.
- **Claro u oscuro, según el teléfono**, sin un ajuste propio. En claro el fondo es crema y la tinta marrón; en oscuro es al revés.
- **Sin botones de guardar:** cada cambio se guarda al hacerlo.
- **El movimiento explica qué pasó.** El círculo que se toca al anotar una serie crece hasta ser el descanso, y su nivel baja con el tiempo. Un nombre tocado en una lista viaja hasta ser el título. Los números ruedan hacia el lado del cambio. Si el teléfono tiene las animaciones reducidas, la app las respeta.

## Etapa 0. Base estable (lista)

Va primero porque las demás dependen del esquema, y cambiarlo después cuesta más.

- [x] `compileSdk` 35 → 36 y Room 2.6.1 → 2.7.2, compatible con KSP2.
- [x] `applicationId` propio: `io.github.robertofabiot.lemonpie`. Android la trata como otra app, así que la anterior se desinstala a mano.
- [x] Ícono y nombre de la app.
- [x] Un solo sembrado de datos, dentro de la transacción que crea la base.
- [x] Borrar todas las rutinas o todos los gimnasios no cierra la app.
- [x] Al cambiar de gimnasio se deja de leer el inventario anterior. Siempre hay un solo gimnasio activo.
- [x] Los pesos aceptan coma decimal y los inválidos no se pueden guardar.
- [x] Esquema definitivo, descrito en [BaseDeDatos.md](BaseDeDatos.md).
- [x] Esquema exportado, sin borrado automático de datos. Como la app es nueva para Android, la base empieza en la versión 1.
- [x] Tests de la base, del cambio de gimnasio y de un recorrido por la app.

**Lista cuando:** una instalación limpia muestra un solo perfil con su inventario, y se puede borrar todo sin que la app se cierre.

## Etapa 1. Motor Squeeze (lista)

Kotlin puro, sin Android ni base de datos, en el paquete `domain`. Se conectó a las pantallas en la Etapa 4.

- [x] La tabla de progresión de este documento.
- [x] Serie fallida, sin perder decimales con objetivos impares.
- [x] Conversión kg ↔ lb. Los cálculos comparan siempre en kg.
- [x] Pesos posibles: lista directa, o barra + discos en pares iguales por lado.
- [x] Progresión por repeticiones para ejercicios sin peso.
- [x] Tests con los ejemplos de [LemonPieAlgorithm.md](LemonPieAlgorithm.md) y los casos límite: sin historial, inventario vacío, peso máximo y mínimo, cambio de gimnasio, kg y lb mezclados.
- [x] Ese documento actualizado con las decisiones cerradas.

**Lista cuando:** todos los ejemplos pasan como tests.

## Etapa 2. Diseño (lista)

- [x] Dibujar las pantallas antes de programarlas: Hoy, Entrenamiento, Descanso, Fin, Rutina, Ejercicio, Gimnasio, Historial y Ajustes.
- [x] Aprobación del diseño.
- [x] Pasarlo a Compose: colores, letra, componentes compartidos y todas las pantallas de lo que la app ya hace.
- [x] Animaciones.

Las pantallas de funciones que todavía no existen llegan con su etapa: ejercicios y edición de rutinas en la 3, primer peso y serie fallida en la 4, historial en la 5.

**Lista cuando:** el diseño está aprobado y el tema nuevo está en la app.

## Etapa 3. Ejercicios y rutinas (lista)

- [x] Separar `LemonPieScreens.kt` (hecho en la Etapa 2).
- [x] Crear, editar y archivar ejercicios, con equipo obligatorio y bilateral o unilateral.
- [x] Constructor: agregar ejercicios, series y repeticiones, reordenar, quitar y asignar días.
- [x] Confirmación antes de borrar rutinas y gimnasios (hecho en la Etapa 2).
- [x] Una rutina vacía no se puede iniciar (hecho en la Etapa 2).
- [x] Los ejercicios sin peso se registran sin pedir uno (adelantado de la Etapa 4).

Una rutina no repite ejercicios, y varias pueden tener el mismo día. Borrar un ejercicio también lo quita de las rutinas.

**Lista cuando:** se puede armar una semana propia desde cero sin los datos de ejemplo.

## Etapa 4. Entrenamiento guiado (lista)

- [x] Pantalla Hoy: la rutina del día con cada ejercicio, su peso y sus repeticiones. En días sin rutina, lo dice y deja elegir otra.
- [x] Peso propuesto por el motor. La primera vez se elige con una rueda.
- [x] El selector recorre solo pesos que existen en el gimnasio activo.
- [x] Bajar el peso tras una serie fallida.
- [x] Los ejercicios sin peso piden una repetición más al cumplir el objetivo.
- [x] La sesión se crea al registrar la primera serie y se puede retomar si la app se cierra.
- [x] Tiempo de descanso en Ajustes, y vibración al terminar aun con la pantalla apagada. La vibración no necesita permisos; el aviso con lo que sigue, sí, y se pide en el primer descanso.

**Falta comprobar en un teléfono real** la vibración con la pantalla apagada: las pruebas confirman que la alarma se programa y que vibra al sonar, pero no cómo la trata cada fabricante.

**Lista cuando:** dos sesiones seguidas de la misma rutina proponen los pesos que predicen los tests del motor.

## Etapa 5. Historial y respaldo (lista)

- [x] Lista simple de entrenamientos con ejercicios, series, peso y RIR.
- [x] Editar y borrar una serie; la siguiente propuesta usa el dato corregido.
- [x] Exportar e importar un archivo con el selector del sistema, validándolo antes de reemplazar nada.

**Falta comprobar en un teléfono real** el selector de archivos: las pruebas contestan por él, así que no cubren cómo guarda cada app, como Drive o Archivos. Tampoco se probó recuperar la copia automática de Android.

**Lista cuando:** exportar, reinstalar e importar deja la app igual que antes.

## Etapa 6. Cierre

- [ ] Prueba completa en un teléfono real durante un entrenamiento.
- [x] Actualizar [FasesFuturas.md](FasesFuturas.md) y agregar capturas y descarga al README.
- [x] Archivo de licencia MIT.
- [x] Dejar preparada la firma. La versión de prueba se instala como otra app, para no tocar los datos de la publicada.
- [x] Crear la clave y publicar la 1.0 beta en GitHub Releases, con los pasos de [Publicar.md](Publicar.md).
- [x] Modo oscuro, desde la 1.0 beta 2.
- [x] Editar y borrar equipos, y contar por placas los que no tienen números.
- [ ] Publicar la 1.0 después de la prueba en el teléfono, prevista para enero de 2027.

## Orden

La Etapa 0 va primero. La 1 y la 2 no dependen entre sí. La 3 necesita el diseño aprobado, la 4 necesita la 1 y la 3, la 5 necesita la 4 y la 6 cierra.
