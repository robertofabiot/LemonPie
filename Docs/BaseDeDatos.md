# Esquema de Base de Datos

El modelo de datos de LemonPie se divide en dos grandes grupos:

1. **Entidades de catálogo y configuración:** definen las rutinas, ejercicios y equipamiento disponible.
2. **Entidades de registro:** almacenan el historial de los entrenamientos y el rendimiento de cada serie.

---

## 1. Entidades de catálogo y configuración

### `Routine`

**Rutina de entrenamiento**

Representa una rutina o día de entrenamiento configurado por el usuario.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `name` | String | Nombre de la rutina. Ej.: `"Día de Empuje"` |

---

### `EquipmentType`

**Tipo de equipamiento**

Define el tipo de equipo utilizado para realizar un ejercicio.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `name` | String | Nombre del equipo. Ej.: `"Mancuerna"`, `"Barra"`, `"Máquina"` |
| `isBilateral` | Boolean | Indica si el peso se registra por lado (`true`) o como peso total (`false`) |

---

### `Exercise`

**Catálogo de ejercicios**

Contiene los ejercicios disponibles en la aplicación.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `name` | String | Nombre del ejercicio. Ej.: `"Press de Banca"` |
| `equipmentTypeId` | Int (FK) | Referencia al tipo de equipamiento utilizado |

---

### `RoutineExercise`

**Ejercicios asignados a una rutina**

Representa la relación entre una rutina y los ejercicios que la componen.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `routineId` | Int (FK) | Referencia a la rutina |
| `exerciseId` | Int (FK) | Referencia al ejercicio |
| `targetSets` | Int | Número de series objetivo. Ej.: `3` |
| `targetReps` | Int | Número de repeticiones objetivo. Ej.: `10` |
| `orderIndex` | Int | Orden de ejecución del ejercicio dentro de la rutina |

---

### `Inventory`

**Pesos físicos disponibles**

Representa los pesos disponibles físicamente para el usuario.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `equipmentTypeId` | Int (FK) | Referencia al tipo de equipamiento |
| `weightValue` | Float | Valor del peso en kg o lb. Ej.: `20.0`, `1.25` |
| `quantity` | Int | Cantidad de unidades disponibles |

---

## 2. Entidades de registro

Estas entidades constituyen el núcleo del sistema de seguimiento y proporcionan los datos necesarios para que el algoritmo de progresión pueda determinar la carga recomendada para futuras sesiones.

### `WorkoutSession`

**Registro de una sesión de entrenamiento**

Representa una ejecución concreta de una rutina en una fecha determinada.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `routineId` | Int (FK) | Rutina ejecutada |
| `date` | Long | Fecha y hora de la sesión almacenada como timestamp |

---

### `SetRecord`

**Registro individual de una serie**

Almacena el rendimiento real obtenido en cada serie durante una sesión.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | Identificador único |
| `sessionId` | Int (FK) | Referencia a la sesión de entrenamiento |
| `routineExerciseId` | Int (FK) | Referencia al ejercicio programado |
| `setNumber` | Int | Número de serie. Ej.: `1`, `2`, `3` |
| `weightUsed` | Float | Peso utilizado durante la serie |
| `repsCompleted` | Int | Número real de repeticiones completadas |
| `hitFailure` | Boolean | Indica si se alcanzó el fallo muscular |

---

## Relaciones principales

La estructura general de relaciones puede resumirse de la siguiente manera:

```text
Routine
   │
   └──< RoutineExercise >── Exercise
              │                │
              │                └──> EquipmentType
              │
              └──< SetRecord
                       │
                       └──> WorkoutSession
                              │
                              └──> Routine


EquipmentType
   │
   └──< Inventory
