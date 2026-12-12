# Endpoints de ejemplo para probar los Casos de Uso (CUs)

Esta guía reúne ejemplos listos para copiar y pegar (`curl` + JSON) para probar los Casos de Uso implementados en el backend usando los datos precargados por `api/src/main/resources/db/seed.sql`.

- **Base URL local:** `http://localhost:8080`
- **Documentación interactiva (Swagger UI):** `http://localhost:8080/swagger-ui.html`
- **Requisitos previos:** tener levantado el backend siguiendo las instrucciones de [`api/README.md`](../api/README.md).

> **Nota sobre autenticación (JWT):** Los endpoints de **CU 001** devuelven un `token` JWT que puede enviarse en las peticiones siguientes con el header:
> ```
> Authorization: Bearer <TOKEN>
> ```
> En entorno de desarrollo local, si no se envía el header `Authorization`, la API usa el usuario/candidato de fallback con ID `1`.

---

## Índice

- [CU 001 — Autenticar Usuario](#cu-001--autenticar-usuario)
- [CU 006 — Importar Candidatos](#cu-006--importar-candidatos)
- [CU 009 — Dar de alta Puesto](#cu-009--dar-de-alta-puesto)
- [CU 013 — Dar de alta Competencia](#cu-013--dar-de-alta-competencia)
- [CU 017 — Dar de alta Factor](#cu-017--dar-de-alta-factor)
- [CU 020 — Gestionar Preguntas](#cu-020--gestionar-preguntas)
- [CU 021 — Dar de alta Pregunta](#cu-021--dar-de-alta-pregunta)
- [CU 022 — Modificar Pregunta](#cu-022--modificar-pregunta)
- [CU 023 — Dar de baja Pregunta](#cu-023--dar-de-baja-pregunta)
- [CU 024 — Gestionar Opciones de Respuesta](#cu-024--gestionar-opciones-de-respuesta)
- [CU 025 — Evaluar Candidatos](#cu-025--evaluar-candidatos)
- [CU 026 — Completar Cuestionario](#cu-026--completar-cuestionario)
- [CU 028 — Emitir Orden de Mérito](#cu-028--emitir-orden-de-mérito)
- [CU 029 — Dar de alta Opción de Respuesta](#cu-029--dar-de-alta-opción-de-respuesta)

---

## CU 001 — Autenticar Usuario

### Login de Consultor (LDAP mock)

Usuarios de prueba disponibles en desarrollo: `LFERNANDEZ` / `admin123` y `MGOMEZ` / `admin123`.

```bash
curl -X POST http://localhost:8080/api/auth/consultor \
  -H "Content-Type: application/json" \
  -d '{
    "usuario": "LFERNANDEZ",
    "contrasena": "admin123"
  }'
```

### Login de Candidato (Cuestionario)

Credenciales de prueba del candidato `1` (Juan Pérez) con cuestionario activo en `seed.sql`:

```bash
curl -X POST http://localhost:8080/api/auth/candidato \
  -H "Content-Type: application/json" \
  -d '{
    "tipoDocumento": "DNI",
    "numeroDocumento": "12345678",
    "clave": "CLAVE123"
  }'
```

---

## CU 006 — Importar Candidatos

Recibe un archivo `.csv` (`multipart/form-data`, campo `file`) delimitado por `;` y **sin** columna `NRO_CANDIDATO` (el número de candidato se asigna automáticamente).

**Ejemplo de archivo `candidatos.csv`:**

```csv
APELLIDO;NOMBRE;NRO_DOCUMENTO;TIPO_DOCUMENTO;FECHA_NACIMIENTO;GENERO;NACIONALIDAD;EMAIL;ESCOLARIDAD;ELIMINADO
ROMERO;VALENTIN;41222333;DNI;1998-05-14;H;Argentina;valentin.romero@example.com;Universitario Completo;False
MORALES;CLARA;39888777;DNI;1996-11-02;M;Uruguay;clara.morales@example.com;Terciario Completo;False
```

**Request:**

```bash
curl -X POST http://localhost:8080/api/candidatos/importar \
  -H "Authorization: Bearer <TOKEN_CONSULTOR>" \
  -F "file=@candidatos.csv;type=text/csv"
```

---

## CU 009 — Dar de alta Puesto

Da de alta un puesto asociando sus competencias requeridas y ponderaciones (rango `0.0` a `10.0`). Las competencias `1` (`COM-01`) y `5` (`TEC-01`) existen en `seed.sql`.

```bash
curl -X POST http://localhost:8080/api/puestos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "TECH-LEAD-01",
    "nombre": "LIDER TECNICO",
    "descripcion": "LIDERAZGO DE EQUIPOS DE DESARROLLO Y DEFINICION DE ARQUITECTURA.",
    "empresa": "TECH SOLUTIONS",
    "caracteristicas": [
      {
        "competenciaId": 1,
        "ponderacion": 8.0
      },
      {
        "competenciaId": 5,
        "ponderacion": 9.0
      }
    ]
  }'
```

---

## CU 013 — Dar de alta Competencia

```bash
curl -X POST http://localhost:8080/api/competencias \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "ADAP-01",
    "nombre": "ADAPTABILIDAD",
    "descripcion": "CAPACIDAD PARA ADAPTARSE CON FLEXIBILIDAD A CAMBIOS DE CONTEXTO Y PRIORIDADES."
  }'
```

---

## CU 017 — Dar de alta Factor

Registra un factor asociado a una competencia existente (`competenciaId: 1` ya posee `nroOrden` `1` y `2` en `seed.sql`, por lo que se usa `nroOrden: 3`).

```bash
curl -X POST http://localhost:8080/api/factores \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "FAC-09",
    "nombre": "COMUNICACION ASERTIVA",
    "descripcion": "CAPACIDAD PARA EXPRESAR IDEAS Y LIMITES DE FORMA CLARA Y RESPETUOSA.",
    "competenciaId": 1,
    "nroOrden": 3
  }'
```

---

## CU 020 — Gestionar Preguntas

Busca preguntas por coincidencia parcial (`contiene`). Exige al menos uno de los parámetros: `competencia`, `factor` o `nombre`.

```bash
curl -X GET "http://localhost:8080/api/preguntas?competencia=COMUNICACION&nombre=EXPRESION"
```

---

## CU 021 — Dar de alta Pregunta

Crea una pregunta asociada a un factor existente (`factorCodigo: "FAC-03"` o `factorId: 3`), con al menos 2 opciones cuya suma de ponderaciones sea exactamente `10.0`.

```bash
curl -X POST http://localhost:8080/api/preguntas \
  -H "Content-Type: application/json" \
  -d '{
    "factorCodigo": "FAC-03",
    "nombre": "TESTING DE INTEGRACION",
    "enunciado": "¿CUAL ES EL PROPOSITO PRINCIPAL DE UNA PRUEBA DE INTEGRACION?",
    "descripcion": "EVALUA CONOCIMIENTOS DE CALIDAD Y PRUEBAS DE SOFTWARE",
    "opciones": [
      {
        "nombre": "VERIFICAR INTERACCION ENTRE COMPONENTES",
        "descripcion": "VALIDA QUE MODULOS Y DEPENDENCIAS COLABOREN CORRECTAMENTE",
        "nroOrden": 1,
        "ponderacion": 7.0
      },
      {
        "nombre": "MEDIR SOLO RENDIMIENTO VISUAL",
        "descripcion": "SOLO VERIFICA COLORES Y TIPOGRAFIAS",
        "nroOrden": 2,
        "ponderacion": 3.0
      },
      {
        "nombre": "REEMPLAZAR COMPILACION",
        "descripcion": "EVITA COMPILAR EL CODIGO FUENTE",
        "nroOrden": 3,
        "ponderacion": 0.0
      }
    ]
  }'
```

---

## CU 022 — Modificar Pregunta

Modifica los datos y opciones de respuesta de una pregunta existente (por ejemplo `id = 1`). Competencia y factor son de solo lectura y la suma de ponderaciones debe seguir siendo `10.0`.

```bash
curl -X PUT http://localhost:8080/api/preguntas/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "PREGUNTA POO ACTUALIZADA",
    "enunciado": "¿QUE ES LA PROGRAMACION ORIENTADA A OBJETOS (POO)?",
    "descripcion": "CONCEPTOS FUNDAMENTALES DE PARADIGMA ORIENTADO A OBJETOS",
    "opciones": [
      {
        "nombre": "OPCION A",
        "descripcion": "UN PARADIGMA BASADO EN OBJETOS, CLASES Y MENSAJES",
        "nroOrden": 1,
        "ponderacion": 10.0
      },
      {
        "nombre": "OPCION B",
        "descripcion": "UN LENGUAJE DE PROGRAMACION ESPECIFICO",
        "nroOrden": 2,
        "ponderacion": 0.0
      }
    ]
  }'
```

---

## CU 023 — Dar de baja Pregunta

Aplica baja lógica sobre la pregunta indicada (responde `204 No Content`).

```bash
curl -X DELETE http://localhost:8080/api/preguntas/1
```

---

## CU 024 — Gestionar Opciones de Respuesta

### Buscar / listar opciones de respuesta

El parámetro `nombre` es opcional (si se omite, devuelve todas las opciones de respuesta).

```bash
curl -X GET "http://localhost:8080/api/opciones-respuesta?nombre=FRECUENCIA"
```

### Obtener detalle de una opción de respuesta por ID (con sus ítems)

```bash
curl -X GET http://localhost:8080/api/opciones-respuesta/1
```

---

## CU 025 — Evaluar Candidatos

Flujo completo del wizard de evaluación usando candidatos sin cuestionario activo en `seed.sql` (IDs `4` y `5`) y el puesto `1` (`DEV-01` — Desarrollador Senior).

### 1. Buscar candidatos activos

```bash
curl -X GET "http://localhost:8080/api/evaluaciones/candidatos?apellido=FERNANDEZ"
```

### 2. Validar candidatos seleccionados

```bash
curl -X POST http://localhost:8080/api/evaluaciones/validar-candidatos \
  -H "Content-Type: application/json" \
  -d '{
    "candidatoIds": [4, 5]
  }'
```

### 3. Listar puestos activos

```bash
curl -X GET http://localhost:8080/api/evaluaciones/puestos
```

### 4. Obtener competencias evaluables de un puesto

```bash
curl -X GET http://localhost:8080/api/evaluaciones/puestos/1/competencias
```

### 5. Previsualizar evaluación y claves generadas

```bash
curl -X POST http://localhost:8080/api/evaluaciones/previsualizar \
  -H "Content-Type: application/json" \
  -d '{
    "puestoId": 1,
    "candidatoIds": [4, 5]
  }'
```

### 6. Confirmar y crear evaluación

> `clavesPorCandidato` es opcional: si se omite, el backend genera las claves aleatorias automáticamente.

```bash
curl -X POST http://localhost:8080/api/evaluaciones \
  -H "Content-Type: application/json" \
  -d '{
    "puestoId": 1,
    "candidatoIds": [4, 5]
  }'
```

### 7. Exportar evaluación a Excel (`.xls`)

```bash
curl -X GET http://localhost:8080/api/evaluaciones/1/exportar-excel \
  -o evaluacion-1.xls
```

---

## CU 026 — Completar Cuestionario

En `seed.sql`, el candidato `1` (Juan Pérez) cuenta con cuestionarios precargados para probar el flujo completo:
- **ID `6`** (`ACTIVO`, clave `CU26ACT1`): ideal para probar instrucciones e inicio.
- **ID `12`** (`EN_PROCESO`, clave `CU26CIE1`): posee 1 único bloque pendiente (`bloque 1`, 6 preguntas asignadas), ideal para probar el envío de respuestas y el cierre con cálculo automático de resultados.

*(Opcionalmente, obtené el token del candidato con **CU 001** usando la clave correspondiente y agregá `-H "Authorization: Bearer <TOKEN_CANDIDATO>"`)*

### 1. Obtener instrucciones del cuestionario

```bash
curl -X GET http://localhost:8080/api/cuestionarios/6/instrucciones
```

### 2. Iniciar o reingresar al cuestionario

```bash
curl -X POST http://localhost:8080/api/cuestionarios/6/iniciar
```

### 3. Responder un bloque del cuestionario (ejemplo de cierre sobre ID `12`, bloque `1`)

```bash
curl -X POST http://localhost:8080/api/cuestionarios/12/bloques/1/respuestas \
  -H "Content-Type: application/json" \
  -d '{
    "respuestas": [
      { "preguntaAsignadaId": 13, "opcionId": 1 },
      { "preguntaAsignadaId": 14, "opcionId": 3 },
      { "preguntaAsignadaId": 15, "opcionId": 30 },
      { "preguntaAsignadaId": 16, "opcionId": 34 },
      { "preguntaAsignadaId": 17, "opcionId": 26 },
      { "preguntaAsignadaId": 18, "opcionId": 28 }
    ]
  }'
```

---

## CU 028 — Emitir Orden de Mérito

En `seed.sql`, el puesto `4` (`ING-DATA-01` — Ingeniero de Datos, empresa `DATA CORP SA`) cuenta con 2 evaluaciones precargadas (IDs `3` y `4`) con 10 cuestionarios en distintos estados para probar el reporte completo.

### 1. Buscar puestos (requiere al menos 1 criterio: `codigo`, `nombre` o `empresa`)

```bash
curl -X GET "http://localhost:8080/api/orden-merito/puestos?nombre=INGENIERO"
```

### 2. Listar evaluaciones de un puesto

```bash
curl -X GET http://localhost:8080/api/orden-merito/puestos/4/evaluaciones
```

### 3. Emitir reporte de orden de mérito

Incluyendo evaluaciones específicas (`evaluacionIds` es opcional; si se omite, incluye todas las evaluaciones del puesto):

```bash
curl -X GET "http://localhost:8080/api/orden-merito/puestos/4?evaluacionIds=3,4"
```

---

## CU 029 — Dar de alta Opción de Respuesta

Registra un conjunto reutilizable de opciones de respuesta con al menos 2 ítems con orden consecutivo a partir de `1`.

```bash
curl -X POST http://localhost:8080/api/opciones-respuesta \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "CALIFICACION DESEMPENO",
    "descripcion": "ESCALA DE CALIFICACION GENERAL DEL DESEMPENO",
    "items": [
      { "orden": 1, "descripcion": "INSUFICIENTE" },
      { "orden": 2, "descripcion": "REGULAR" },
      { "orden": 3, "descripcion": "BUENO" },
      { "orden": 4, "descripcion": "EXCELENTE" }
    ]
  }'
```
