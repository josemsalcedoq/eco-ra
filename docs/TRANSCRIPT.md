# Transcript de la sesión — ECO-RA

Sesión de trabajo del 06 de junio de 2026 (Claude Code).
Registro crudo completo: `transcript-sesion.jsonl` (mismo directorio).

## Resumen de la conversación

**1. Solicitud inicial.** Se pidió revisar en detalle seis diseños de una app
para un emprendimiento y dar opinión experta sobre cómo construirla en Android
Studio con microservicios, dejando todo en un documento `.md`.

**2. Entrega de imágenes.** Se compartieron los seis mockups de ECO-RA
("Cuadernos Ecológicos"): login, propósito, inicio, mapa de zonas contaminadas
del distrito, gráficos estadísticos ambientales y catálogo de productos
ecológicos con precios en soles. Copias en `docs/mockups/`.

**3. Informe técnico.** Se produjo `ECO-RA-analisis-tecnico.md`
(copia en este directorio; original en `~/Documents/`). Puntos centrales:

- ECO-RA son dos productos: tienda eco (núcleo de ingresos) + capa cívica
  ambiental (diferenciador, bloqueada por la fuente de datos).
- Login del mockup mezcla campos de registro; correcciones propuestas.
- Stack Android: Kotlin, Jetpack Compose, MVVM/Clean, Hilt, Retrofit, Room,
  Vico, MapLibre u Google Maps, Firebase Auth/FCM.
- Microservicios: no como punto de partida; monolito modular o BaaS, con
  criterios explícitos de cuándo y cómo migrar.
- Plan de 4 fases; Fase 1 = tienda con checkout WhatsApp + Yape/Plin.
- Riesgo principal: datos ambientales verificables (OpenAQ, WAQI,
  SENAMHI/OEFA, reportes ciudadanos o carga manual declarada).

**4. Ajustes de redacción.** El informe se reescribió en tono de informe
profesional directo, sin marco narrativo ni tercera persona.

**5. Especificaciones BDD/TDD.** Se generó la suite de `specs/`:

- 7 features Gherkin en español (~70 escenarios) con etiquetas de origen
  `@mockup` / `@inferido` / `@recomendado` y de fase `@fase1..3`.
- 9 archivos Kotlin de especificación TDD (red-first, no compilan a
  propósito): dominio puro, 6 ViewModels y 2 tests de UI en Compose.
- Mapa y gráficos especificados contra la interfaz `EnvironmentRepository`
  con fakes, para no casarse con ninguna fuente de datos.

**Hallazgos al especificar contra los mockups:**

- Resumen del distrito (mockup 4): los conteos 5/9/8/6 (total 28) no
  reproducen los porcentajes mostrados 18/32/28/22 (la aritmética da
  18/32/29/21). Pendiente confirmar la regla con diseño —
  `ResumenDistritoTest.kt`.
- ICA (mockup 5): solo se confirma el par 78 → "Moderado"; la tabla completa
  de cortes depende del estándar AQI que se adopte —
  `ClasificadorIcaTest.kt`.

**6. Archivo de la sesión.** Se copiaron a `docs/` los mockups, el transcript
crudo, el informe y este resumen.

## Preguntas abiertas al cierre de la sesión

1. Fuente de los datos de contaminación y frecuencia de actualización
   (bloquea Fase 2).
2. Regla de redondeo del resumen del distrito.
3. Estándar AQI para los cortes del ICA.
4. Cobertura y operación de entrega de pedidos.
5. Quién administra catálogo y pedidos (define el panel de administración).
