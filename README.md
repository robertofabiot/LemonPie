# LemonPie

LemonPie es una aplicación móvil para Android de código abierto, diseñada con un enfoque hiper-minimalista para gestionar rutinas de gimnasio.

Su objetivo principal es uno solo: **optimizar la sobrecarga progresiva y asegurar el entrenamiento al fallo muscular real.**

Sin gráficos innecesarios, sin rachas y sin insignias. LemonPie está construida para abrirse durante el entrenamiento, indicar el peso y las repeticiones objetivo, registrar el rendimiento real y cronometrar el descanso.

---

## Stack Tecnológico

Para asegurar un desarrollo moderno, estable y alineado con las mejores prácticas actuales de desarrollo nativo en Android, el proyecto utiliza:

- **Lenguaje:** Kotlin
- **Interfaz de usuario:** Jetpack Compose
- **Arquitectura:** MVVM (Model-View-ViewModel)
- **Base de datos local:** Room
- **Navegación:** Jetpack Navigation Compose

### Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose |
| Arquitectura | MVVM |
| Base de datos | Room |
| Navegación | Jetpack Navigation Compose |

---

## Funcionalidades principales

### Algoritmo Squeeze

El corazón de LemonPie. El sistema analiza el rendimiento de cada serie y determina automáticamente qué peso utilizar en la siguiente sesión y, de ser necesario, regula la carga dentro de la misma sesión, basándose **únicamente** en:

- Repeticiones objetivo
- Repeticiones realizadas
- Repeticiones en reserva (RIR)
- Inventario físico disponible

---

## Squeeze Logic & Snap and Convert

La lógica de progresión se basa en la idea de **"exprimir" el rendimiento del músculo antes de aumentar la carga** y adaptarse a la realidad física de tu gimnasio.

1. **Progresión entre sesiones:** Al terminar un ejercicio, LemonPie calcula un peso teórico para la siguiente sesión:
   - Si se cumple el objetivo con **RIR > 0** (con margen de esfuerzo), la carga teórica sube un 5%.
   - Si se cumple el objetivo al límite (**RIR 0**), la carga teórica sube un 2.5%.
   - Si faltaron 1 o 2 repeticiones a RIR 0, la carga se mantiene.
   - Si el rendimiento fue muy inferior (faltaron más de 2 repeticiones a RIR 0), la carga teórica se reduce un 10%.

2. **Snap & Convert:** El peso teórico calculado rara vez existe en la vida real (ej. 84 kg en mancuernas). LemonPie cruza este peso con el **inventario físico real** de tu gimnasio, realiza conversiones (kg ↔ lb) si es necesario, y redondea inteligentemente hacia la mancuerna o combinación de discos más cercana disponible.

3. **Autorregulación Intra-sesión:** La fatiga normal no reduce la carga. Sin embargo, si sufres un colapso extremo de rendimiento en medio de un ejercicio (ej. sacar menos de la mitad de las repeticiones objetivo), el algoritmo interviene reduciendo la carga al siguiente peso inferior disponible de tu inventario.

---

## Documentación Adicional

Para entender a fondo las entrañas de LemonPie, puedes consultar la documentación detallada del proyecto:
- [📖 Esquema de Base de Datos (Room)](Docs/BaseDeDatos.md)
- [📖 Algoritmo de Progresión Completo](Docs/LemonPieAlgorithm.md)
- [📖 Fases de Desarrollo Detalladas](Docs/FasesFuturas.md)

---

## Roadmap

El desarrollo está estructurado en 5 fases clave, orientadas a modelar un entorno de entrenamiento hiper-realista:

### Fase 1: Perfiles de Entorno e Inventario Granular
- Creación de perfiles de gimnasio (Ej. "Principal", "Casa").
- Inventario Híbrido: Registro de pesas físicas reales (mancuernas, discos, etc.) con soporte para unidades mixtas (kg y lb simultáneamente).

### Fase 2: Catálogo de Ejercicios y Vínculos Físicos
- Gestor maestro de ejercicios.
- Asignación estricta de equipo (vincular cada ejercicio obligatoriamente a una barra, mancuerna, etc., para conectar con el inventario físico).

### Fase 3: Constructor de Rutinas (Planificación Estática)
- Ensamblaje de rutinas por días.
- Fijación de metas estáticas (series y repeticiones objetivo), **sin** ingresar pesos predefinidos manualmente.

### Fase 4: Motor de Autorregulación y UI de Entrenamiento (El Núcleo)
- UI estricta, limpia y guiada.
- Implementación del Algoritmo Z (progresión matemática basada en RIR y reps).
- Implementación de la lógica **Snap & Convert** (cruce del algoritmo Z con el inventario del perfil activo).
- Autorregulación intra-sesión ante colapsos extremos.

### Fase 5: Analítica y Preservación Local
- Historial de sesiones y consultas de rendimiento.
- Edición retrospectiva para corrección de errores.
- Gestor de respaldo seguro (exportación/importación de base de datos para prevenir pérdida de información).

---

## Filosofía del proyecto

LemonPie no busca convertirse en otra aplicación de fitness llena de métricas, gráficos y elementos de gamificación.

La aplicación debe responder únicamente a las preguntas importantes durante un entrenamiento:

> **¿Qué tengo que hacer?**
>
> **¿Qué hice realmente?**
>
> **¿Qué debería hacer la próxima vez?**

Todo lo demás es secundario.
