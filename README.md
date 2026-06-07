# ECO-RA — Especificaciones BDD / TDD

Suite de especificaciones ejecutables derivada de los seis diseños de la app
(login, propósito, inicio, mapa, gráficos estadísticos, productos), para
arrancar el proyecto en Android Studio con enfoque spec-first.

Contexto y decisiones de arquitectura: ver `docs/ECO-RA-analisis-tecnico.md`
(copia del informe; original en `~/Documents/`).

## Estructura

```
eco-ra/
├── README.md
├── docs/
│   ├── ECO-RA-analisis-tecnico.md    # informe técnico (copia)
│   ├── TRANSCRIPT.md                 # resumen legible de la sesión
│   ├── transcript-sesion.jsonl       # registro crudo de la sesión
│   └── mockups/                      # las 6 imágenes de referencia
│       ├── 01-login.jpeg
│       ├── 02-proposito.jpeg
│       ├── 03-inicio.png
│       ├── 04-mapa.jpeg
│       ├── 05-graficos.jpeg
│       └── 06-productos.jpeg
└── specs/
    ├── bdd/                      # Gherkin en español (Cucumber / guion de QA)
    │   ├── 01_autenticacion.feature
    │   ├── 02_registro.feature
    │   ├── 03_inicio_proposito.feature
    │   ├── 04_mapa.feature
    │   ├── 05_graficos.feature
    │   ├── 06_productos.feature
    │   └── 07_carrito_checkout.feature
    └── tdd/
        ├── unit/                 # JUnit + MockK + Turbine (red-first)
        │   ├── domain/
        │   │   ├── ValidadoresTest.kt
        │   │   ├── ClasificadorIcaTest.kt
        │   │   └── ResumenDistritoTest.kt
        │   ├── LoginViewModelTest.kt
        │   ├── RegistroViewModelTest.kt
        │   ├── MapaViewModelTest.kt
        │   ├── GraficosViewModelTest.kt
        │   ├── CatalogoViewModelTest.kt
        │   └── CarritoViewModelTest.kt
        └── androidTest/          # Compose UI tests
            ├── LoginScreenTest.kt
            └── CatalogoScreenTest.kt
```

## Convención de origen — leer antes que nada

No todo lo especificado aparece dibujado en los mockups. Cada escenario y test
lleva una etiqueta de origen para no mezclar lo diseñado con lo deducido:

| Etiqueta | Significado |
|---|---|
| `@mockup` | Visible tal cual en una de las seis pantallas |
| `@inferido` | No dibujado, pero implicado por los mockups (ej.: el botón "+" implica un carrito; "Regístrate aquí" implica una pantalla de registro) |
| `@recomendado` | Corrección o adición del informe técnico (ej.: login de 2 campos, checkout por WhatsApp/Yape, ocultar ratings sin reseñas) |

Si un escenario `@recomendado` contradice al mockup (caso login), manda el
informe; el encabezado del feature lo explica.

## Matriz de trazabilidad

| Pantalla | Feature BDD | Tests TDD | Origen |
|---|---|---|---|
| Img 1 — Login | `01_autenticacion` | `LoginViewModelTest`, `ValidadoresTest`, `LoginScreenTest` | Mockup + Recomendado (login corregido a 2 campos) |
| (sin mockup) Registro | `02_registro` | `RegistroViewModelTest` | Inferido (absorbe usuario/zona del mockup 1) |
| Img 3 — Inicio | `03_inicio_proposito` | — | Mockup |
| Img 2 — Propósito | `03_inicio_proposito` | — | Mockup |
| Img 4 — Mapa | `04_mapa` | `MapaViewModelTest`, `ResumenDistritoTest` | Mockup |
| Img 5 — Gráficos | `05_graficos` | `GraficosViewModelTest`, `ClasificadorIcaTest` | Mockup |
| Img 6 — Productos | `06_productos` | `CatalogoViewModelTest`, `CatalogoScreenTest` | Mockup |
| (sin mockup) Carrito/Checkout | `07_carrito_checkout` | `CarritoViewModelTest` | Inferido (botón "+") + Recomendado (WhatsApp/Yape) |

Etiquetas de fase según el plan del informe: `@fase1` (tienda + auth),
`@fase2` (mapa + gráficos), `@fase3` (pagos, reseñas).

## Estado de los archivos Kotlin

Los `.kt` de `specs/tdd/` son **especificaciones, no código ejecutable**: las
clases que referencian (`LoginViewModel`, `EnvironmentRepository`, etc.) aún
no existen. No compilan a propósito — son el "rojo" inicial del ciclo TDD.
Implementar los tipos hasta ponerlos en verde, en ese orden.

Decisión deliberada: los ViewModels de mapa y gráficos se especifican contra
una **interfaz** `EnvironmentRepository` con fakes en los tests. La fuente de
datos ambientales (OpenAQ / SENAMHI / reportes ciudadanos / carga manual)
sigue sin decidirse — ver informe, sección 5 — y las specs no deben casarse
con ninguna.

## Migración al proyecto Android Studio

1. Crear proyecto: *Empty Activity (Compose)* — paquete `com.ecora.app`,
   minSdk 26, Kotlin DSL.
2. Dependencias de test (verificar versiones vigentes):
   `junit`, `mockk`, `kotlinx-coroutines-test`, `turbine`,
   `androidx.compose.ui:ui-test-junit4`, `truth`.
3. Mover archivos:
   - `specs/tdd/unit/**` → `app/src/test/java/com/ecora/app/`
   - `specs/tdd/androidTest/**` → `app/src/androidTest/java/com/ecora/app/`
   - `specs/bdd/*.feature` → `app/src/androidTest/assets/features/` si se usa
     Cucumber-Android, o mantenerlas como guion de QA manual y criterios de
     aceptación por historia.
4. Trabajar feature por feature: elegir un escenario, escribir/activar su
   test, implementar hasta verde, refactorizar. Fase 1 primero
   (`01`, `02`, `06`, `07`); `04` y `05` quedan bloqueadas por la decisión de
   fuente de datos.

## Preguntas abiertas que las specs dejan marcadas

- Regla de redondeo del resumen del distrito: los conteos del mockup
  (5/9/8/6 zonas) no reproducen exactamente los porcentajes mostrados
  (18/32/28/22) — ver `ResumenDistritoTest`.
- Tabla completa de categorías del ICA: el mockup solo confirma 78 → Moderado;
  los demás cortes dependen del estándar AQI que se adopte — ver
  `ClasificadorIcaTest`.
- Fuente de datos ambientales (bloquea Fase 2).
- Operación de entrega de pedidos (zona de cobertura, datos requeridos en el
  checkout).
