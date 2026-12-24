Esta es la idea original del proyecto. Las cinco fases están hechas en la versión 1.0, con estos cambios. Cómo quedó cada cosa está en el [plan de cierre](PlanDeCierre.md).

| Fase | Qué cambió al construirla |
|---|---|
| 1. Perfiles e inventario | Se marca qué pesos existen, sin cantidades: se asume que hay discos suficientes. |
| 2. Catálogo de ejercicios | Cada ejercicio dice además si se hace un lado por vez. |
| 3. Constructor de rutinas | Cada rutina se asigna a uno o más días de la semana, y la app abre con la que toca. |
| 4. Motor y entrenamiento | Al cumplir el objetivo, el peso sube siempre al siguiente que existe, aunque no sea el más cercano. La primera vez se elige con una rueda. Hay descanso con aviso, y los ejercicios sin peso progresan en repeticiones. |
| 5. Historial y respaldo | El historial es una lista por mes. El respaldo es un solo archivo que la app revisa antes de importar. |

# Fase 1: Perfiles de Entorno e Inventario Granular

El objetivo de esta fase es modelar la disponibilidad física del equipo en la vida real.

- **Gestor de Perfiles:** Creación de perfiles de gimnasio (Ej. "Principal", "Casa"). La interfaz debe permitir cambiar el gimnasio activo con un solo clic.

- **Inventario Híbrido:** Un sistema de registro para cada gimnasio donde se ingresan las pesas físicas disponibles.

  - Se debe poder especificar el tipo de equipo (Mancuernas, Discos, Kettlebells).

  - Se debe poder registrar en unidades mixtas (Ej. Mancuernas de 5, 10, 15 lbs y mancuernas de 10, 15, 20 kg coexistiendo en el mismo perfil).

  - En el caso de los discos, se debe registrar la cantidad exacta disponible de cada peso.

# Fase 2: Catálogo de Ejercicios y Vínculos Físicos

Creación del diccionario maestro de movimientos.

- **Gestión de Ejercicios (CRUD):** Interfaz para agregar, editar o eliminar ejercicios de la base de datos.

- **Asignación Estricta de Equipo:** Todo ejercicio creado debe atarse obligatoriamente a un tipo de equipo (Ej. "Press de Banca" -> "Barra", "Curl Bicep" -> "Mancuernas"). Esto es vital para que la pantalla de entrenamiento sepa qué parte del inventario y qué algoritmo matemático usar más adelante.

# Fase 3: Constructor de Rutinas (Planificación Estática)

La interfaz para armar el plan de entrenamiento.

- **Ensamblaje de la Rutina:** Pantalla para buscar ejercicios del catálogo y agregarlos a un "Día" específico (Ej. Día de Empuje).

- **Fijación de Metas Estáticas:** Al agregar el ejercicio, el usuario únicamente define la cantidad de series (sets) y las repeticiones objetivo.

- **Cero Pesos Predefinidos:** El sistema no pedirá ni guardará ningún peso objetivo en esta etapa.

- **Reordenamiento:** Capacidad de alterar el orden de ejecución de los ejercicios dentro de la rutina.

# Fase 4: Motor de Autorregulación y UI de Entrenamiento (El Núcleo)

Aquí se concentra la lógica pesada de hipertrofia y sobrecarga progresiva.

- **UI Estricta y Limpia:** La interfaz mostrará una instrucción directa sin histórico visible (Ej. "4 sets y 10 repes con 65 kg").

- **Algoritmo de Cálculo de Peso Teórico:**

  - Busca el último registro de ese ejercicio. Si no hay historial, el campo de peso arranca en blanco para que el usuario calibre.

  - **Progresión (Entre Sesiones):** Utiliza una matriz basada estrictamente en RIR y Repeticiones. Sugiere incrementos agresivos (5%) con RIR > 0, conservadores (2.5%) con RIR 0, mantenimiento ante un margen de fallo aceptable (1 o 2 reps), o descargas (-10%) si no se alcanza el objetivo.

  - **Autorregulación Intra-sesión:** A diferencia de sistemas tradicionales, la fatiga normal (caída leve de repeticiones a RIR 0) NO penaliza ni reduce el peso sugerido para las siguientes series. Solo intervendrá recomendando una bajada de peso ante un **colapso extremo** (sacar menos de la mitad de las repeticiones objetivo).

- **Ajuste a la Realidad (Snap & Convert):**

  - El peso (Z) calculado se cruza con el inventario del gimnasio activo.

  - Si el entorno cambió y las unidades son distintas, el sistema hace la conversión automática (kg <-> lb) y redondea hacia la mancuerna real o la combinación de discos más cercana que de verdad exista en ese gimnasio.

- **Controles Restringidos:** El selector de peso no es un input de texto libre. Solo permite elegir los pesos que el algoritmo determinó como posibles según el inventario.

- **Inputs de Ejecución:** Campos obligatorios para ingresar las repeticiones efectivamente logradas y el RIR al terminar cada serie.

# Fase 5: Analítica y Preservación Local

Garantizar la integridad de los datos y la revisión de la fatiga a lo largo del tiempo.

- **Historial de Sesiones:** Vista de calendario o lista cronológica para consultar entrenamientos pasados (ejercicios, series, pesos, RIR).

- **Corrección de Errores:** Capacidad de modificar o borrar una serie guardada accidentalmente.

- **Gestor de Respaldo Seguro:** Herramienta para exportar los archivos de la base de datos hacia el almacenamiento público del sistema (fuera del directorio privado de la app) y para importar respaldos anteriores, protegiendo los datos contra reseteos del entorno virtual.
