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

### Configuración de rutinas

Permite crear rutinas personalizadas, asignando:

- Ejercicios
- Series (sets)
- Rangos de repeticiones objetivo
- Pesos iniciales

### Modo de entrenamiento activo

Una interfaz minimalista que guía al usuario ejercicio por ejercicio.

Para cada serie, la aplicación:

1. Muestra el objetivo de la serie.
2. Indica el peso y las repeticiones objetivo.
3. Permite registrar el rendimiento real.
4. Registra si se alcanzó el fallo muscular.
5. Inicia automáticamente el temporizador de descanso.

### Algoritmo Squeeze

El corazón de LemonPie.

El sistema analiza el rendimiento de cada serie y determina automáticamente qué peso utilizar en la siguiente sesión, tomando en cuenta:

- Repeticiones objetivo
- Repeticiones realizadas
- Fallo muscular
- Repeticiones en reserva (RIR)

---

## Squeeze Logic

La lógica de progresión se basa en la idea de **"exprimir" el rendimiento del músculo antes de aumentar la carga**.

Después de cada serie, LemonPie toma una decisión siguiendo estas reglas:

| Resultado | Acción para la siguiente sesión |
|---|---|
| Repeticiones objetivo alcanzadas + fallo muscular | Aumentar peso |
| Repeticiones objetivo alcanzadas + sin fallo | Aumentar peso |
| Fallo muscular no alcanzado, independientemente de las repeticiones | Mantener peso y recomendar llegar al fallo |
| Repeticiones objetivo no alcanzadas + fallo muscular | Reducir peso |

El objetivo es evitar progresiones arbitrarias y utilizar el rendimiento real del usuario como base para determinar la siguiente carga.

---

## Roadmap

El desarrollo está dividido en fases para facilitar el aprendizaje de Kotlin y mantener una arquitectura limpia y escalable.

### Fase 1: Fundamentos y base de datos

- Configuración del proyecto en Android Studio.
- Diseño del esquema de base de datos relacional.
- Definición de entidades:
  - `Routine`
  - `Exercise`
  - `WorkoutSession`
  - `SetRecord`
- Implementación de Room.
- Pruebas locales de operaciones CRUD:
  - Crear
  - Leer
  - Actualizar
  - Eliminar

### Fase 2: Interfaz de configuración

- Introducción a Jetpack Compose.
- Creación de las pantallas de configuración.
- Gestión de rutinas y splits.
- Adición y configuración de ejercicios.
- Configuración de series y rangos de repeticiones.

### Fase 3: Core Loop — Modo entrenamiento

- Desarrollo de la pantalla de entrenamiento activo.
- Implementación del flujo ejercicio → serie → descanso.
- Registro del peso utilizado.
- Registro de repeticiones realizadas.
- Registro del fallo muscular.
- Implementación del temporizador de descanso automático.

### Fase 4: Motor de progresión

- Implementación de la `Squeeze Logic`.
- Separación de la lógica mediante casos de uso (`Use Cases`).
- Análisis del rendimiento de la sesión actual.
- Cálculo de la carga recomendada para la siguiente sesión.
- Integración del motor de progresión con Room.

### Fase 5: Refinamiento y código abierto

- Revisión y refactorización del código.
- Mejora de la arquitectura.
- Implementación de inyección de dependencias con Hilt, si resulta necesario.
- Pruebas de la aplicación.
- Corrección de errores.
- Preparación de la primera versión funcional para uso diario.
- Publicación del proyecto como código abierto.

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
