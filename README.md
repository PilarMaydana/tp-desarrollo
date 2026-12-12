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

## Ejecución local y documentación por módulo

Cada módulo del proyecto cuenta con su propio `README.md` con las instrucciones detalladas para ejecutarse localmente:

- **Backend (Spring Boot) y Base de Datos (H2 en memoria):** consultar [`api/README.md`](api/README.md) *(cómo levantar la API, consola web de H2, carga automática de `schema.sql` y `seed.sql`, y acceso a Swagger UI)*.
- **Frontend (Next.js):** consultar [`frontend/capital_humano_consultora/README.md`](frontend/capital_humano_consultora/README.md) *(instalación de dependencias, servidor de desarrollo, build y arquitectura de componentes)*.
- **Endpoints de ejemplo para probar los CUs:** consultar [`docs/endpoints-cu.md`](docs/endpoints-cu.md) *(ejemplos listos para copiar y pegar con `curl` y JSON usando los datos iniciales de la base de datos)*.

## Estructura del proyecto

```
├── api/          # Backend (Spring Boot + base H2 en memoria) → ver api/README.md
├── frontend/     # Frontend (Next.js) → ver frontend/capital_humano_consultora/README.md
├── docs/         # Documentación del proyecto y endpoints de ejemplo (docs/endpoints-cu.md)
└── .github/      # Templates de PR y CI
```
