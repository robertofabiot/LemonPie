# Base de datos

LemonPie guarda todo en una base SQLite local, manejada con Room. Las tablas se dividen en dos grupos: las de **configuración** (gimnasios, equipo, ejercicios y rutinas) y las de **registro** (sesiones y series).

```mermaid
erDiagram
    GymProfile ||--o{ Inventory : tiene
    EquipmentType ||--o{ Inventory : clasifica
    EquipmentType ||--o{ Exercise : usa
    Routine ||--o{ RoutineExercise : contiene
    Exercise ||--o{ RoutineExercise : aparece
    Routine ||--o{ WorkoutSession : genera
    GymProfile |o--o{ WorkoutSession : ubica
    WorkoutSession ||--o{ SetRecord : registra
    Exercise ||--o{ SetRecord : mide
```

## Configuración

### `gym_profiles`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `name` | String | Por ejemplo, "Principal". |
| `isActive` | Boolean | Solo un gimnasio está activo a la vez. |
| `unitSystem` | `KG`, `LB`, `HYBRID` | Unidades que admite. |

### `equipment_types`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `name` | String | Por ejemplo, "Mancuernas". |
| `loadType` | Ver abajo | Cómo se arma el peso. |
| `isArchived` | Boolean | Borrado, pero con ejercicios en el historial. |

| `loadType` | Significado |
|---|---|
| `DIRECT` | El peso se elige de la lista: mancuernas, poleas, máquinas. También los que se cuentan por placas. |
| `PLATE_LOADED` | Barra más discos iguales a cada lado. |
| `PLATES` | Los discos que se cargan en la barra. |
| `BODYWEIGHT` | Sin peso ni inventario. |

### `inventory`

Los pesos que existen en cada gimnasio. No guarda cantidades: se asume que hay discos suficientes. La combinación de gimnasio, equipo, peso y unidad no se repite.

Un equipo sin números tiene una sola fila con unidad `STACK`, y `weightValue` es cuántas placas tiene. Como está en el inventario, la misma polea puede tener números en un gimnasio y placas en otro. Los pesos marcados que tenía no se borran: vuelven si deja de contarse por placas.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `gymProfileId` | Int (FK) | Se borra junto con el gimnasio. |
| `equipmentTypeId` | Int (FK) | |
| `weightValue` | Double | Por ejemplo, `22.5`. |
| `unit` | `KG`, `LB`, `STACK` | |

### `exercises`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `name` | String | Lo elige el usuario. |
| `equipmentTypeId` | Int (FK) | |
| `isUnilateral` | Boolean | Si se hace un lado a la vez. Se anota el lado que hizo menos repeticiones. |
| `isArchived` | Boolean | Oculto, pero con su historial. |

### `routines`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `name` | String | |
| `weekDays` | Int | Días asignados, un bit por día: lunes = 1, martes = 2, miércoles = 4, hasta domingo = 64. |
| `isArchived` | Boolean | Oculta, pero con su historial. |

### `routine_exercises`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `routineId` | Int (FK) | Se borra junto con la rutina. |
| `exerciseId` | Int (FK) | |
| `targetSets` | Int | Series objetivo. |
| `targetReps` | Int | Repeticiones objetivo. |
| `orderIndex` | Int | Posición en la rutina. |

## Registro

### `workout_sessions`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `routineId` | Int (FK) | |
| `gymProfileId` | Int? (FK) | Queda vacío si se borra el gimnasio. |
| `startedAt` | Long | Fecha en milisegundos. |
| `finishedAt` | Long? | Vacío mientras la sesión sigue abierta. Se puede retomar hasta 12 horas después de `startedAt`. |

### `set_records`

Cada serie apunta al ejercicio y copia el objetivo de ese momento, así que editar una rutina no altera el historial.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int (PK) | |
| `sessionId` | Int (FK) | Se borra junto con la sesión. |
| `exerciseId` | Int (FK) | |
| `setNumber` | Int | |
| `targetReps` | Int | Objetivo al momento de hacerla. |
| `weightUsed` | Double | Total con barra, el de una con mancuernas, cuántas placas o 0 sin peso. |
| `unit` | `KG`, `LB`, `STACK` | |
| `repsCompleted` | Int | |
| `rir` | Int | 0, 1, 2 o 3, donde 3 significa 3 o más. |

## Respaldo

Exportar escribe un JSON con las ocho tablas, el tiempo de descanso, la fecha y la versión de la base (`Backup`). Importar sigue tres pasos:

1. **Leer.** Se descarta lo que no tenga ese formato, sea de una versión más nueva o traiga valores imposibles.
2. **Probar.** Se carga en una base vacía en memoria, que rechaza relaciones rotas, como una serie de un ejercicio que no está.
3. **Reemplazar.** Se borra e inserta todo en una sola transacción, con los mismos ids. Si algo falla, los datos quedan como estaban.

Aparte, la copia automática de Android incluye la base y las preferencias. Solo deja afuera `device`, con lo que vale únicamente en ese teléfono. Las reglas están en `data_extraction_rules.xml` y, para Android 11 y anteriores, en `backup_rules.xml`.

## Reglas

- **El historial no se pierde.** Una rutina o un ejercicio con series registradas no se borra: se archiva. Un ejercicio borrado o archivado también sale de las rutinas. Un equipo no se puede borrar mientras lo use algún ejercicio, y se archiva si solo lo usan los archivados.
- **Corregir una serie alcanza.** El próximo peso se calcula siempre desde las series, así que no hay nada más que actualizar. La excepción es el objetivo de un ejercicio sin peso, que está en `routine_exercises` y se corrige en la misma transacción.
- **Lo que no está acá.** El tiempo de descanso y si ya se pidió permiso para avisos se guardan en las preferencias de la app (`Settings`).
- **Datos iniciales.** `DatabaseSeed` los inserta en la misma transacción que crea las tablas.
- **Cambios de esquema.** Todo cambio sube la versión, lleva su migración y tiene que seguir leyendo los respaldos de versiones anteriores. Los esquemas exportados están en `app/schemas`. Si falta una migración, la app falla al abrir en lugar de borrar los datos. `MigrationTest` abre con la versión de ahora una base creada con cada una de las anteriores.

| Versión | Cambio |
|---|---|
| 1 | La de la 1.0 beta. |
| 2 | `equipment_types.isArchived`. |
