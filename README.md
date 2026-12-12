# TP Desarrollo

## Flujo de trabajo con Git

### Ramas

| Rama | Propósito |
|------|-----------|
| `main` | Código estable. **Solo se mergea vía PR con aprobación.** |
| `feat/<nombre>` | Nueva funcionalidad (ej: `feat/login-usuario`) |
| `fix/<nombre>` | Corrección de bug |
| `test/<nombre>` | Agregado o mejora de tests |
| `docs/<nombre>` | Cambios en documentación |
| `chore/<nombre>` | Tareas de mantenimiento (configs, deps, CI) |

### Convenciones de commits

Usamos [Conventional Commits](https://www.conventionalcommits.org/):

```
<tipo>: <descripción corta>
```

**Tipos válidos:**

| Tipo | Cuándo usarlo |
|------|---------------|
| `feat` | Nueva funcionalidad |
| `fix` | Corrección de bug |
| `test` | Agregar o actualizar tests |
| `docs` | Cambios en documentación |
| `chore` | Mantenimiento, dependencias, configs |
| `refactor` | Reestructuración sin cambiar comportamiento |

**Ejemplos:**
```
feat: agregar endpoint de registro de usuario
fix: corregir validación de email duplicado
test: agregar tests para servicio de autenticación
docs: documentar endpoints de la API
chore: actualizar dependencias de Spring Boot
```

### Workflow para cada cambio

```bash
# 1. Crear rama desde main actualizado
git checkout main
git pull origin main
git checkout -b feat/mi-feature

# 2. Trabajar y commitear
git add .
git commit -m "feat: descripción del cambio"

# 3. Pushear la rama
git push -u origin feat/mi-feature

# 4. Crear Pull Request en GitHub → pedir review → squash merge
```

> ⚠️ **Nunca pushear directo a `main`.** Todo cambio entra por PR con al menos 1 aprobación.

## Ejecución local y documentación

### Inicio rápido

1. **Base de datos y Backend (Spring Boot + H2 en memoria):**
   Al iniciar la API desde `api/`, Spring Boot crea automáticamente las tablas y carga los datos iniciales ejecutando `api/src/main/resources/db/schema.sql` y `api/src/main/resources/db/seed.sql`.

   ```bash
   cd api
   # En Windows:
   mvnw.cmd spring-boot:run
   # En Linux / macOS:
   ./mvnw spring-boot:run
   ```

   - **API:** `http://localhost:8080`
   - **Swagger UI:** `http://localhost:8080/swagger-ui.html`
   - **Consola H2:** `http://localhost:8080/h2-console` *(JDBC URL: `jdbc:h2:mem:capitalhumano`, usuario: `sa`, sin contraseña)*

2. **Tests unitarios y cobertura (JUnit + Mockito + JaCoCo):**

   ```bash
   cd api
   # En Windows:
   mvnw.cmd test
   # En Linux / macOS:
   ./mvnw test
   ```

   El reporte de cobertura se genera en `api/target/site/jacoco/index.html`.

3. **Frontend (Next.js):**

   ```bash
   cd frontend/capital_humano_consultora
   npm install
   npm run dev
   ```

   - **Aplicación Web:** `http://localhost:3000`

### Documentación por módulo y artefactos de entrega

- **Backend y BD:** [`api/README.md`](api/README.md) *(detalle de arranque, H2, Swagger y tests)*.
- **Frontend:** [`frontend/capital_humano_consultora/README.md`](frontend/capital_humano_consultora/README.md) *(arquitectura de componentes, rutas, design tokens y scripts)*.
- **Endpoints de ejemplo para probar los CUs:** [`docs/endpoints-cu.md`](docs/endpoints-cu.md) *(peticiones `curl` y JSON usando los datos iniciales de `seed.sql`)*.
- **Diagramas de Diseño de Sistemas:** [`docs/diagramas/`](docs/diagramas/) *(Diagrama de Clases, DER y Diagramas de Secuencia)*.

## Estructura del proyecto

```
├── api/            # Backend (Spring Boot + base H2 en memoria) → ver api/README.md
├── frontend/       # Frontend (Next.js) → ver frontend/capital_humano_consultora/README.md
├── docs/           # Endpoints de ejemplo (docs/endpoints-cu.md) y diagramas (docs/diagramas/)
└── .github/        # Templates de PR y CI
```
