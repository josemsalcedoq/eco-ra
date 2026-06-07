# ECO-RA — Informe de revisión técnica

Junio de 2026

Este informe evalúa la viabilidad de construir ECO-RA como aplicación Android,
a partir de los seis diseños disponibles (login, propósito, inicio, mapa de
zonas contaminadas, gráficos estadísticos y catálogo de productos). Recoge
observaciones pantalla por pantalla, la arquitectura recomendada, una posición
clara sobre el tema de microservicios y un plan de fases con costos estimados.
Donde falta información, se señala explícitamente en lugar de asumir.

## 1. Qué es realmente el producto

Lo primero que hay que decir es que ECO-RA no es una app, son dos:

1. Una **tienda de productos ecológicos** (cuadernos, lapiceros, kits; precios
   en soles). Esto es lo que genera ingresos y lo más barato de lanzar.
2. Una **plataforma cívica de información ambiental** (mapa de zonas
   contaminadas del distrito, estadísticas de aire, agua, ruido). Esto es lo
   que diferencia al producto y genera retención, pero su valor depende por
   completo de tener datos reales detrás.

La sinergia entre ambas es buena —la conciencia ambiental alimenta la compra de
productos eco— pero conviene tratarlas como dos entregables con riesgos y
tiempos distintos, no como un solo bloque. Mi recomendación de fondo: lanzar
primero la tienda, y no escribir una línea del mapa hasta tener resuelta la
fuente de datos (sección 5).

## 2. Observaciones sobre los diseños

El trabajo de diseño es bueno. La identidad visual es coherente, la barra de
navegación inferior se mantiene constante en todas las pantallas y los patrones
(chips de filtro, cards, carruseles) son los correctos según Material Design.
Dicho esto, hay varios puntos que corregir antes de pasar a desarrollo.

**Login.** Tal como está dibujado, es un formulario de registro con el título
equivocado. Un inicio de sesión pide correo (o usuario) y contraseña; aquí se
piden cuatro campos, incluyendo "Zona", en cada ingreso. La zona del usuario se
captura una vez —en el registro o en el perfil— y se reutiliza. La etiqueta
"Gmail" debe ser "Correo electrónico": se va a aceptar cualquier proveedor.
Falta la recuperación de contraseña, que no es opcional en producción. Y
agregaría inicio de sesión con Google: con Firebase Auth es poco trabajo y
reduce de forma medible el abandono en el registro.

**Propósito.** Contenido estático bien estructurado. No necesita backend; yo lo
serviría desde Remote Config o un JSON remoto para poder editarlo sin publicar
una versión nueva. El botón "Súmate al cambio" hoy no lleva a ninguna parte
visible; debería desembocar en una acción concreta (registrarse, ver productos,
reportar una zona).

**Inicio.** Funciona como hub de navegación, pero duplica lo que ya hace la
barra inferior. Le daría contenido dinámico —producto destacado, dato ambiental
del día, alerta de la zona del usuario— para que la pantalla justifique su
existencia.

**Mapa.** Es la pantalla más ambiciosa y la mejor resuelta a nivel de UX:
leyenda por niveles, filtros por tipo de contaminación, card de detalle al
tocar un pin, resumen agregado del distrito. El problema no es de diseño sino
de fondo, y lo trato en la sección 5 porque es el riesgo principal del
proyecto.

**Gráficos estadísticos.** Misma observación de fondo que el mapa. Además,
cifras como "1,245 personas afectadas" o "230 casos respiratorios" son
afirmaciones de salud pública; publicarlas sin fuente citable (MINSA, DIRESA,
municipalidad) expone al proyecto a un problema de credibilidad serio. La
fuente debe aparecer en pantalla. En lo técnico no hay nada exótico: estos
gráficos se resuelven con Vico (librería de charts nativa de Compose) y el
gauge del ICA se dibuja con Canvas.

**Productos.** El catálogo está bien planteado, pero los mockups cubren solo la
vitrina. Falta el detalle de producto, el carrito, el checkout y el historial
de pedidos, que en mi experiencia son cerca del 40% del esfuerzo de un
e-commerce. Dos observaciones más: las reseñas con conteos ("120 reseñas") no
van a existir el día del lanzamiento, y mostrar números inventados daña la
confianza más de lo que ayuda —las dejaría para una fase posterior, limitadas a
compradores verificados—. Y sobre pagos en Perú: para validar no hace falta
pasarela; checkout por WhatsApp con Yape o Plin resuelve las primeras ventas
sin integración ni comisiones. Culqi, Mercado Pago, Niubiz o Izipay vienen
después, cuando haya volumen que lo justifique.

## 3. Stack Android

Nada de lo diseñado requiere tecnología fuera del stack estándar actual:

| Capa | Elección | Comentario |
|---|---|---|
| Lenguaje / UI | Kotlin, Jetpack Compose, Material 3 | Estas pantallas se arman rápido en Compose |
| Arquitectura | MVVM + Clean (ui / domain / data) | Con Hilt para inyección de dependencias |
| Navegación | Navigation Compose | Una sola Activity |
| Red | Retrofit + OkHttp + Kotlinx Serialization | |
| Persistencia | Room (caché offline) + DataStore (sesión) | |
| Imágenes | Coil | |
| Mapas | MapLibre/OSM o Google Maps SDK | Ver nota de costos en la sección 7 |
| Gráficos | Vico | |
| Auth / push / crashes | Firebase Auth, FCM, Crashlytics | |

Sobre la estructura del proyecto: para un equipo de una a tres personas, un
solo módulo Gradle organizado por paquetes (`ui.auth`, `ui.map`, `ui.shop`,
`domain`, `data`) es suficiente. La multi-modularización por features tiene
sentido con equipos más grandes; antes de eso es ceremonia.

## 4. Backend y la pregunta de los microservicios

Sobre microservicios, la posición es directa: **no son el punto de partida**,
y esto viene de haber trabajado con ellos.
Los microservicios resuelven dos problemas concretos: equipos grandes que se
pisan entre sí, y componentes con necesidades de escalado muy distintas.
ECO-RA hoy no tiene ninguno de los dos. Lo que sí tendría desde el día uno son
los costos: cada servicio exige despliegue, monitoreo y logs propios, y un bug
que cruza tres servicios cuesta varias veces más de diagnosticar que el mismo
bug en un monolito. Pagar esa factura con cero usuarios no tiene justificación.

Las dos rutas que sí recomiendo:

**Ruta A — BaaS (Firebase o Supabase).** La más rápida para validar. Firebase
cubre autenticación, base de datos (Firestore), almacenamiento de imágenes,
funciones para la lógica de pedidos y notificaciones, sin administrar
servidores. Supabase es la alternativa si los datos del mapa y las
estadísticas piden SQL real (PostgreSQL). Con cualquiera de las dos se llega a
un MVP en dos o tres meses con costo de infraestructura prácticamente nulo.

**Ruta B — Monolito modular.** Si quieren backend propio: un solo servicio
(Spring Boot o NestJS) desplegado en Railway, Render, Fly.io o Cloud Run, con
PostgreSQL, organizado internamente en módulos con fronteras limpias:

```
api/
 ├─ auth           usuarios, sesiones, zonas
 ├─ catalog        productos, categorías, favoritos
 ├─ orders         carrito, pedidos, pagos
 ├─ environment    zonas, mediciones, estadísticas
 └─ notifications  FCM, alertas
```

Esas fronteras internas son, deliberadamente, los futuros microservicios. La
migración se hace módulo por módulo, y solo cuando aparezca alguna de estas
señales: más de cuatro o cinco desarrolladores trabajando en el mismo
repositorio; un módulo que necesita escalar distinto del resto (por ejemplo,
`environment` ingiriendo datos de sensores cada minuto mientras el catálogo
está quieto); o un módulo que pide otra tecnología (procesamiento de datos en
Python, digamos). Llegado ese punto, la arquitectura objetivo es la conocida:
API Gateway al frente, servicios con base de datos propia, y un broker de
eventos (RabbitMQ o Kafka) para los flujos asíncronos tipo "pedido creado →
notificar → descontar stock". Kubernetes, recién cuando haya algo que
orquestar.

El error que veo cometer con frecuencia es el inverso: arrancar con seis
servicios "porque así escala", y terminar con un sistema distribuido que nadie
del equipo puede operar. Con el monolito modularizado, extraer un servicio es
cortar por una costura que ya existe; no se pierde nada por esperar.

## 5. El riesgo principal: los datos ambientales

Todo el valor de la mitad cívica de la app descansa en una pregunta que los
diseños no responden: **de dónde salen los datos**. "Zona Industrial – Norte:
contaminación muy alta" no vale nada si lo tipeó alguien a mano, y el público
al que apunta esta app es precisamente el que va a preguntarse por la fuente.

Opciones a investigar, en orden de esfuerzo:

1. **OpenAQ** — API abierta y gratuita de calidad del aire; hay que verificar
   si tiene cobertura del distrito en cuestión.
2. **WAQI / AQICN** — API de índice de calidad del aire con token gratuito.
3. **Fuentes peruanas oficiales** — SENAMHI publica calidad del aire para Lima;
   OEFA y la municipalidad distrital pueden tener reportes. Puede requerir
   convenio, o al menos trabajo de extracción de informes públicos.
4. **Reportes ciudadanos** — los vecinos reportan basura, ruido o quemas con
   foto y ubicación. Convierte el mapa en algo vivo y comunitario —la versión
   más interesante del producto—, pero exige moderación de contenido.
5. **Carga manual desde un panel de administración** — aceptable para un
   prototipo o una demo académica, siempre que la app lo declare ("datos
   referenciales").

Esta decisión es previa al desarrollo del mapa. Construir primero la pantalla
y buscar los datos después es hacer las cosas al revés.

## 6. Seguridad y cumplimiento

Lo mínimo, sin discusión: contraseñas con bcrypt o argon2 si hay backend
propio (con Firebase Auth viene resuelto); HTTPS en toda la API; JWT de corta
duración con refresh token; toda validación de permisos en el servidor, porque
un APK se decompila en minutos y nada de lo que viva en el cliente es
confiable; claves de API fuera del APK o con restricciones configuradas. Y un
punto que suele olvidarse: si la app guarda ubicación de usuarios, aplica la
Ley de Protección de Datos Personales (Ley 29733) — política de privacidad
publicada y consentimiento explícito.

## 7. Plan de fases y costos

**Fase 1 — Tienda (6 a 8 semanas).** Login y registro corregidos sobre
Firebase Auth, propósito, inicio, catálogo con favoritos y caché offline, y
checkout por WhatsApp + Yape/Plin. El objetivo de esta fase es uno solo:
comprobar con ventas reales que alguien compra. Incluye la publicación en Play
Store; ojo con que las cuentas nuevas de desarrollador exigen un período de
prueba cerrada con testers antes de poder publicar en producción, así que hay
que planificarlo con anticipación.

**Fase 2 — Capa ambiental (4 a 6 semanas).** Mapa con filtros y gráficos, con
la fuente de datos ya asegurada y citada en pantalla. Si se opta por reportes
ciudadanos, entra aquí.

**Fase 3 — E-commerce completo (4 a 6 semanas).** Pasarela de pagos (comparar
comisiones vigentes de Culqi, Mercado Pago e Izipay), carrito e historial de
pedidos, reseñas de compradores verificados, notificaciones push.

**Fase 4 — Crecimiento.** Panel web de administración; y una pieza que no está
en los diseños pero vale la pena: gamificación que cruce las dos mitades
—puntos por reciclar o reportar zonas, canjeables por descuentos en la
tienda—. Es el mecanismo natural de retención de este producto. La
extracción de microservicios, solo si aparecen las señales de la sección 4.

Costos de arranque: cuenta de Google Play (25 USD, pago único), dominio
(10–40 USD/año), Firebase o Supabase en capa gratuita (verificar límites
vigentes), hosting del backend propio si se elige la ruta B (0–10 USD/mes en
los proveedores mencionados). Sobre mapas: no doy por hecha la capa gratuita
de Google Maps Platform porque sus condiciones cambian; hay que verificar los
precios vigentes, y MapLibre con OpenStreetMap es una alternativa seria que
elimina ese costo por completo. Las pasarelas no tienen costo fijo, cobran
comisión por transacción (en el orden del 3–4%, a confirmar).

En total, validar la idea cuesta menos de 100 dólares de infraestructura. El
costo real del proyecto es el tiempo de desarrollo, lo cual es un argumento
más para no gastarlo en arquitectura que el negocio todavía no necesita.

## 8. Conclusión

El proyecto es viable y el diseño está por encima del promedio para esta
etapa. Tres conclusiones:

Primero, la tienda es el negocio y se puede lanzar en dos meses con
infraestructura casi gratuita; que las primeras ventas reales decidan lo
demás. Segundo, la capa ambiental es lo que hace especial al producto, pero
está bloqueada por una decisión que no es técnica: conseguir datos
verificables. Tercero, microservicios no por ahora; monolito modular o BaaS,
con las costuras preparadas para cortar cuando el crecimiento lo pida.

Quedan cuatro preguntas que conviene responder antes de escribir código: de
dónde salen los datos de contaminación y cada cuánto se actualizan; si la
venta y entrega es solo dentro del distrito y cómo se opera; quién administra
catálogo y pedidos en el día a día (eso define el panel de administración); y
si hay capacidad para sostener las dos mitades del producto a la vez o se
secuencian como propongo.
