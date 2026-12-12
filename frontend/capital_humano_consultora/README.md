# Consultora Capit@l Humano - Frontend Next.js

Arquitectura Frontend desarrollada en **Next.js (App Router)** y **TypeScript**, basada fielmente en la especificación de componentes y sistema de diseño de la consultora.

---

## 🏛️ Estructura y Capas de la Arquitectura

```
frontend/capital_humano_consultora/
├── app/                               # Next.js App Router (Páginas y Layouts)
│   ├── login/page.tsx                 # CU 01: Login (Consultor vs Candidato)
│   ├── dashboard/page.tsx             # Panel principal y gestión de puestos
│   ├── candidatos/
│   │   └── importar/page.tsx          # CU 06: Importación masiva de candidatos vía CSV
│   ├── puestos/
│   │   └── nuevo/page.tsx             # CU 09: Crear Nuevo Puesto (Notched fields + DualTransfer)
│   ├── competencias/
│   │   ├── page.tsx                   # Listado de competencias
│   │   └── nueva/page.tsx             # CU 13: Dar de alta competencia
│   ├── factores/
│   │   └── nuevo/page.tsx             # CU 17: Dar de alta factor
│   ├── preguntas/
│   │   ├── page.tsx                   # CU 20/23: Gestión y baja de preguntas
│   │   ├── nuevo/page.tsx             # CU 21: Dar de alta pregunta
│   │   └── [id]/editar/page.tsx       # CU 22: Modificar pregunta
│   ├── opciones-respuesta/
│   │   ├── page.tsx                   # CU 24: Gestionar opciones de respuesta
│   │   └── nueva/page.tsx             # CU 29: Dar de alta opción de respuesta
│   ├── evaluaciones/
│   │   └── nueva/page.tsx             # CU 25: Evaluar Candidatos (Wizard/Stepper + Transfer)
│   ├── candidato/
│   │   └── cuestionario/page.tsx      # Portal del Candidato (EvaluationCards)
│   ├── cuestionario/
│   │   ├── layout.tsx                 # Layout de ejecución del cuestionario
│   │   └── [id]/page.tsx              # CU 26: Completar cuestionario por bloques y timer
│   ├── orden-merito/
│   │   ├── page.tsx                   # CU 28: Selección de puesto y evaluaciones
│   │   └── [puestoId]/reporte/page.tsx # CU 28: Reporte y exportación de Orden de Mérito
│   ├── globals.css                    # Design Tokens CSS y directivas Tailwind
│   ├── layout.tsx                     # RootLayout con tipografía Roboto y AuthProvider
│   └── page.tsx                       # Landing con redirección según sesión
│
├── features/                          # Módulos por Caso de Uso / dominio
│   ├── candidatos/                    # CU 06: Carga CSV y validación de candidatos
│   ├── competencia/                   # CU 13: Alta y listado de competencias
│   ├── cu001-autenticar-usuario/      # CU 01: Autenticación de consultor y candidato
│   ├── cu009-alta-puesto/             # CU 09: Alta de puesto y ponderaciones
│   ├── cu017-alta-factor/             # CU 17: Alta de factor
│   ├── cu020-gestionar-preguntas/     # CU 20/23: Grilla, filtros y baja de preguntas
│   ├── cu021-alta-pregunta/           # CU 21/22: Formulario de alta y edición de pregunta
│   ├── cuestionario/                  # CU 26: Instrucciones, bloques y respuestas
│   ├── dashboard/                     # Dashboard inicial del consultor
│   ├── evaluacion/                    # CU 25: Wizard de evaluación de candidatos
│   ├── opcionrespuesta/               # CU 24/29: Gestión y alta de opciones de respuesta
│   ├── ordenmerito/                   # CU 28: Orden de mérito
│   └── pregunta/                      # Tipos y helpers de preguntas
│
├── components/                        # Catálogo de Componentes Reutilizables
│   ├── ui/                            # Nivel 1: Primitivas / Átomos
│   │   ├── Button/                    # Variantes primary, secondary, secondary-soft, icon
│   │   ├── Input/                     # Inputs con iconos, toggle password y soporte react-hook-form
│   │   ├── Select/                    # Selector desplegable con chevron estilizado
│   │   ├── Textarea/                  # Área de texto multilínea con borde focus
│   │   ├── Checkbox/                  # Casilla personalizada con fondo lavanda (#CDCEE6)
│   │   ├── Badge/                     # Etiquetas de estado (in-progress, finished, expired)
│   │   ├── Icon/                      # Mapeo unificado a iconos Lucide
│   │   └── Divider/                   # Separadores horizontales y verticales
│   │
│   ├── molecules/                     # Nivel 2: Moléculas funcionales
│   │   ├── Breadcrumbs/               # Navegación jerárquica de migas de pan
│   │   ├── NotchedField/              # Material Notched Outline con etiqueta que corta el borde
│   │   ├── SegmentedControl/          # Píldora de selección de rol (Consultor vs Candidato)
│   │   ├── SearchFilterBar/           # Barra adaptable con filtros y botón buscar
│   │   ├── Stepper/                   # Indicador de pasos guiados (Wizard)
│   │   ├── UserProfileBadge/          # Avatar circular (#EADDFF) y datos de usuario en Topbar
│   │   └── EmptyState/                # Placeholder para listas vacías
│   │
│   ├── organisms/                     # Nivel 3: Organismos de negocio
│   │   ├── Topbar/                    # Barra superior con marca, usuario y logout
│   │   ├── Sidebar/                   # Drawer colapsable con RBAC dinámico
│   │   ├── DualTransferList/          # Dos cajas de asignación con ponderaciones (0-10)
│   │   ├── DataTable/                 # Tabla interactiva con selección activa (#EADDFF)
│   │   ├── EvaluationCard/            # Tarjeta de cuestionario para el portal del candidato
│   │   └── ActionToolbar/             # Barra de acciones al pie (Aceptar, Cancelar, CRUD)
│   │
│   └── layouts/                       # Nivel 4: Plantillas de Página
│       ├── DashboardLayout/           # Layout Full-Width (Pantalla completa con Topbar y Sidebar)
│       └── AuthLayout/                # Tarjeta centrada para Login
│
├── context/                           # Estado Global de React
│   ├── AuthContext.tsx                # Sesión, usuario activo y cierre de sesión
│   └── SidebarContext.tsx             # Apertura y cierre del drawer lateral
│
├── hooks/                             # Custom Hooks
│   └── usePuestos.ts                  # Carga, filtrado y eliminación de puestos
│
├── types/                             # Modelos y DTOs de TypeScript
│   ├── auth.ts                        # Roles, usuarios y credenciales
│   ├── puesto.ts                      # Puestos, empresas y filtros
│   ├── competencia.ts                 # Competencias y ponderaciones (0 a 10)
│   ├── candidato.ts                   # Postulantes y filtros
│   └── evaluacion.ts                  # Estados y cuestionarios
│
├── schemas/                           # Validación de Formularios con Zod
│   ├── auth.schema.ts                 # Validaciones de login
│   ├── competencia.schema.ts          # Validación de competencia
│   └── puesto.schema.ts               # Validación de puesto y competencias ponderadas (min 1, 0-10)
│
├── services/                          # Capa de Servicios y Conexión Backend
│   ├── apiClient.ts                   # Fetch genérico con token Bearer y manejo de errores
│   ├── authService.ts                 # Login/logout e integración con Spring Boot
│   ├── puestoService.ts               # CRUD de puestos y consulta de empresas/competencias
│   ├── candidatoService.ts            # Búsqueda de postulantes
│   └── evaluacionService.ts           # Consulta de cuestionarios del candidato
│
└── constants/                         # Constantes del Sistema
    ├── tokens.ts                      # Valores Hex y tipografía del Design System
    ├── routes.ts                      # Mapeo de rutas de la aplicación
    └── navigation.ts                  # Enlaces del Sidebar filtrados por rol
```

---

## 🎨 Design Tokens

- **Primario Corporativo:** `#3F2581`
- **Primario Claro / Acentos:** `#896ECB`
- **Fondo Contenedor Suave:** `#F4F0FF` / `#EADDFF`
- **Header Topbar:** `#3B3B3B`
- **Sidebar Drawer:** `#2E2E2E`
- **Fondo Canvas Figma:** `#DDDDDD`
- **Botones Estándar:** `#D8D8D8` (Hover `#C0C0C0`)
- **Botones Secundarios Soft:** `#CDCEE6` (Hover `#B8B9DA`)
- **Estados:**
  - `in-progress` (Verde): `#1B8354`
  - `finished` (Neutral): `#4A4A4A`
  - `expired` (Rojo): `#D32F2F`

---

## 🚀 Cómo ejecutar el proyecto

1. **Instalar dependencias:**
   ```bash
   npm install
   ```

2. **Ejecutar servidor de desarrollo:**
   ```bash
   npm run dev
   ```

3. **Compilar para producción:**
   ```bash
   npm run build
   ```

4. **Verificación de linter y tipado:**
   ```bash
   npm run lint
   npx tsc --noEmit
   ```
