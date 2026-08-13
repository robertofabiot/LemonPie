# LemonPie — Algoritmo Final de Progresión y Autorregulación

## 1. Objetivo

El objetivo exclusivo de LemonPie es la **hipertrofia mediante sobrecarga progresiva**.

El algoritmo debe ser:

* Simple.
* Determinista.
* Predecible.
* Fácil de implementar.
* Basado exclusivamente en el rendimiento del entrenamiento.

No se utilizan variables externas al entrenamiento.

### Variables excluidas

El algoritmo no considera:

* Sueño.
* Alimentación.
* Estrés.
* Estado de ánimo.
* Problemas personales.
* Recuperación percibida.
* Descanso entre sesiones.
* Factores psicológicos.
* Deloads programados.
* Periodización compleja.

LemonPie únicamente interpreta el rendimiento registrado.

---

# 2. Datos de entrada

Para cada ejercicio y sesión se registran:

* `targetReps`: repeticiones objetivo.
* `targetSets`: número de series objetivo.
* `actualReps`: repeticiones realizadas.
* `rir`: RIR registrado.
* `currentWeight`: peso utilizado.
* Historial del ejercicio.

El algoritmo utiliza principalmente:

1. Repeticiones realizadas respecto al objetivo.
2. RIR.
3. Peso utilizado.

---

# 3. Filosofía de progresión

El RIR es la principal métrica de esfuerzo.

### Interpretación

| RIR  | Interpretación                                   |
| ---- | ------------------------------------------------ |
| `0`  | Límite técnico / máximo esfuerzo de la serie     |
| `1`  | Muy cerca del límite                             |
| `2`  | Margen de esfuerzo                               |
| `3+` | Demasiado margen para el objetivo de hipertrofia |

Para LemonPie, el objetivo es llevar las series de trabajo hacia **RIR 0**.

Un RIR mayor que 0 indica que el peso todavía permite más rendimiento y, por lo tanto, favorece una progresión de carga mayor.

---

# 4. Progresión entre sesiones

La progresión de la próxima sesión se determina al terminar el entrenamiento.

## Regla principal

```text
IF actualReps >= targetReps AND rir > 0:
    aumentar peso un 5%

ELSE IF actualReps >= targetReps AND rir == 0:
    aumentar peso un 2.5%

ELSE IF actualReps >= targetReps - 2 AND rir == 0:
    mantener peso

ELSE IF actualReps < targetReps - 2 AND rir == 0:
    reducir peso un 10%

ELSE:
    mantener peso
```

---

# 5. Interpretación de cada caso

## Caso A — Objetivo cumplido con RIR > 0

Ejemplo:

```text
Objetivo: 10 reps
Peso: 80 kg
Resultado: 10 reps @ RIR 2
```

El usuario alcanzó el objetivo con margen de esfuerzo.

```text
nextWeight = currentWeight × 1.05
```

Resultado:

```text
80 kg → 84 kg teóricos
```

Posteriormente se aplica `Snap & Convert` para encontrar el peso físicamente disponible.

---

## Caso B — Objetivo cumplido con RIR 0

Ejemplo:

```text
Objetivo: 10 reps
Peso: 80 kg
Resultado: 10 reps @ RIR 0
```

El usuario alcanzó el objetivo llegando al límite.

```text
nextWeight = currentWeight × 1.025
```

Resultado:

```text
80 kg → 82 kg teóricos
```

La progresión es menor que cuando existe RIR > 0.

---

## Caso C — Faltaron 1 o 2 repeticiones con RIR 0

Ejemplo:

```text
Objetivo: 10 reps
Resultado: 9 reps @ RIR 0
```

o:

```text
Objetivo: 10 reps
Resultado: 8 reps @ RIR 0
```

El atleta llegó al límite pero todavía se encuentra dentro de la zona de adaptación.

```text
nextWeight = currentWeight
```

El peso se mantiene.

---

## Caso D — Rendimiento muy inferior al objetivo

Ejemplo:

```text
Objetivo: 10 reps
Resultado: 6 reps @ RIR 0
```

Como:

```text
6 < 10 - 2
```

el rendimiento se considera insuficiente.

```text
nextWeight = currentWeight × 0.90
```

El peso se reduce un 10% para la próxima sesión.

---

# 6. Autorregulación intra-sesión

La progresión entre sesiones y la autorregulación dentro de una sesión son mecanismos independientes.

La autorregulación intra-sesión existe únicamente para responder a un **colapso extremo del rendimiento**.

## Regla principal

El peso **no se reduce por una caída normal de repeticiones entre series**.

Ejemplo:

```text
Objetivo: 4 × 10
Peso: 65 kg

Serie 1 → 10 reps @ RIR 0
Serie 2 → 8 reps @ RIR 0
Serie 3 → 7 reps @ RIR 0
Serie 4 → 7 reps @ RIR 0
```

El peso permanece en:

```text
65 kg
```

La fatiga normal entre series no provoca una reducción automática.

---

# 7. Colapso extremo intra-sesión

Solo se modifica el peso si el rendimiento cae por debajo de la mitad del objetivo.

```text
IF actualReps < targetReps / 2:
    reducir al siguiente peso disponible
```

Ejemplo:

```text
Objetivo: 10 reps

Serie:
4 reps @ RIR 0
```

Como:

```text
4 < 5
```

se considera un colapso extremo.

LemonPie recomienda el **siguiente peso inferior disponible**.

No se realiza una reducción porcentual fija.

---

# 8. Regla de autorregulación

```text
Serie actual
    ↓
Registrar reps + RIR
    ↓
¿actualReps < targetReps / 2?
    │
    ├── NO → mantener peso
    │
    └── SÍ → seleccionar siguiente peso inferior disponible
```

No existen otras reducciones intra-sesión.

---

# 9. Progresión entre sesiones vs. intra-sesión

Estas dos lógicas nunca deben mezclarse.

## Próxima sesión

Utiliza:

```text
targetReps
actualReps
rir
currentWeight
```

Su objetivo es determinar el nuevo peso base del ejercicio.

## Próxima serie

Utiliza:

```text
targetReps
actualReps
currentWeight
inventory
```

Su único objetivo es responder a un colapso extremo del rendimiento durante la sesión actual.

---

# 10. Peso teórico

La progresión primero genera un peso matemático:

```text
theoreticalWeight
```

Ejemplo:

```text
currentWeight = 80 kg
rir > 0
→ 80 × 1.05
→ 84 kg
```

El resultado todavía no es necesariamente un peso físicamente utilizable.

---

# 11. Snap & Convert

El peso teórico se adapta al inventario del gimnasio activo.

El sistema debe:

1. Convertir entre `kg` y `lb` cuando sea necesario.
2. Determinar qué pesos son físicamente posibles.
3. Seleccionar el peso realizable más apropiado.
4. Mostrar únicamente opciones existentes en el inventario.

Ejemplo:

```text
Peso teórico: 84 kg

Inventario:
82.5 kg
85 kg
87.5 kg
```

El sistema selecciona:

```text
85 kg
```

---

# 12. Regla de redondeo

La dirección del redondeo depende de la razón por la que se produjo la progresión.

### RIR > 0

El usuario tenía margen de esfuerzo.

Se favorece el redondeo hacia arriba:

```text
84 kg → 85 kg
```

### RIR 0

El usuario ya alcanzó el límite.

Se selecciona el peso disponible matemáticamente más cercano:

```text
82.5 kg
84 kg teóricos
85 kg

→ seleccionar el más cercano
```

---

# 13. Unidades e inventario

El inventario puede contener unidades mixtas.

Ejemplo:

```text
Mancuernas:
5 lb
10 lb
15 lb
10 kg
15 kg
20 kg
```

LemonPie debe trabajar internamente con una unidad normalizada para realizar cálculos.

La interfaz puede mostrar la unidad correspondiente al equipamiento utilizado.

---

# 14. Ejemplo completo

## Rutina

```text
Ejercicio: Bench Press
Objetivo: 3 × 10
Peso inicial: 80 kg
```

## Sesión 1

```text
Serie 1 → 10 @ RIR 2
Serie 2 → 10 @ RIR 1
Serie 3 → 10 @ RIR 0
```

Se evalúa el rendimiento global y se determina la progresión.

```text
80 × 1.05 = 84 kg
```

Inventario:

```text
82.5 kg
85 kg
```

Como la progresión fue impulsada por RIR > 0, se favorece el incremento:

```text
Peso siguiente = 85 kg
```

---

## Sesión 2

```text
Serie 1 → 10 @ RIR 0
Serie 2 → 9 @ RIR 0
Serie 3 → 8 @ RIR 0
```

El rendimiento queda dentro de `targetReps - 2`.

```text
Peso siguiente = 85 kg
```

---

## Sesión 3

```text
Serie 1 → 10 @ RIR 0
Serie 2 → 10 @ RIR 0
Serie 3 → 10 @ RIR 0
```

El objetivo fue cumplido completamente a RIR 0.

```text
85 × 1.025 = 87.125 kg
```

El inventario determina el peso físico más apropiado.

---

# 15. Principios fundamentales

LemonPie debe respetar siempre estas reglas:

1. El único objetivo es **hipertrofia**.
2. El RIR es una métrica central de esfuerzo.
3. `RIR 0` representa el límite técnico de la serie.
4. Un RIR mayor indica que existe margen de esfuerzo.
5. El rendimiento respecto a las repeticiones objetivo determina si el peso se aumenta, mantiene o reduce.
6. La progresión entre sesiones es independiente de la autorregulación intra-sesión.
7. La caída normal de repeticiones entre series no provoca reducción de peso.
8. Solo un colapso extremo permite reducir peso durante la sesión.
9. No existen deloads programados.
10. No existen variables externas al entrenamiento.
11. Todos los ejercicios utilizan la misma filosofía de progresión.
12. El peso teórico siempre debe transformarse en un peso físicamente realizable.
13. El inventario del gimnasio activo es una restricción física del algoritmo.
14. El algoritmo debe permanecer simple y determinista.
