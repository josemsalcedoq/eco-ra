# language: es
# Pantalla origen: Imagen 4 — "MAPA — Zonas contaminadas del distrito".
#
# BLOQUEADOR DE FASE 2: la fuente de los datos ambientales no está decidida
# (OpenAQ / SENAMHI / reportes ciudadanos / carga manual). Estas specs se
# escriben contra la interfaz EnvironmentRepository y valen para cualquiera.

@fase2
Característica: Mapa de zonas contaminadas
  Como usuario autenticado
  quiero ver las zonas contaminadas del distrito en un mapa con filtros
  para conocer el impacto ambiental cerca de mí

  Antecedentes:
    Dado que inicié sesión
    Y navego a la pantalla "Mapa"

  @mockup @smoke
  Escenario: Las zonas se muestran como pines coloreados por nivel
    Dado que el distrito tiene zonas registradas con distintos niveles
    Entonces veo un pin por cada zona, coloreado según su nivel
    Y veo la leyenda "Nivel de contaminación"

  @mockup
  Esquema del escenario: Color del pin según nivel de contaminación
    Dado que existe una zona con nivel "<nivel>"
    Entonces su pin se muestra de color "<color>"

    Ejemplos:
      | nivel    | color    |
      | Muy alta | rojo     |
      | Alta     | naranja  |
      | Moderada | amarillo |
      | Baja     | verde    |
      | Muy baja | turquesa |

  @mockup
  Esquema del escenario: Filtrar zonas por tipo de contaminación
    Cuando presiono el filtro "<filtro>"
    Entonces solo veo los pines de zonas cuyo tipo incluye "<filtro>"
    Y el chip "<filtro>" se muestra seleccionado

    Ejemplos:
      | filtro       |
      | Aire         |
      | Residuos     |
      | Agua         |
      | Ruido        |
      | Áreas verdes |

  @mockup
  Escenario: El filtro "Todos los niveles" restaura el mapa completo
    Dado que apliqué el filtro "Aire"
    Cuando presiono "Todos los niveles"
    Entonces veo nuevamente todos los pines del distrito

  @mockup
  Escenario: Tocar un pin muestra la tarjeta de resumen de la zona
    Cuando toco el pin de "Zona Industrial – Norte"
    Entonces veo una tarjeta con el nombre "Zona Industrial – Norte"
    Y el nivel "Muy alta" en color rojo
    Y el tipo principal "Aire y residuos"
    Y el impacto "Alto"
    Y el botón "Ver detalles"

  @inferido
  Escenario: Ver detalles abre la pantalla de la zona
    Dado que la tarjeta de "Zona Industrial – Norte" está visible
    Cuando presiono "Ver detalles"
    Entonces veo la pantalla de detalle de la zona con su historial de mediciones

  @mockup
  Escenario: Resumen del distrito con porcentajes por nivel
    Dado que el distrito tiene 5 zonas "Muy alta", 9 "Alta", 8 "Moderada" y 6 "Baja/Muy baja"
    Entonces veo el "Resumen del distrito" con un porcentaje y conteo por nivel
    Y los porcentajes se calculan a partir de los conteos
    Y los porcentajes mostrados suman 100
    # PREGUNTA ABIERTA: con esos conteos (total 28), el redondeo aritmético da
    # 18/32/29/21 pero el mockup muestra 18/32/28/22. Confirmar con diseño la
    # regla de redondeo (o si los porcentajes no salen del conteo de zonas).
    # Ver ResumenDistritoTest.kt.

  @mockup
  Escenario: Carrusel de zonas destacadas
    Entonces veo la sección "Zonas destacadas" con tarjetas deslizables
    Y cada tarjeta muestra foto, etiqueta de nivel, tipos e impacto
    Y el enlace "Ver todas" abre el listado completo de zonas

  @inferido
  Escenario: Permiso de ubicación concedido
    Dado que concedí el permiso de ubicación
    Entonces el mapa muestra mi posición con un punto azul
    Y el botón de centrar me lleva a mi ubicación

  @inferido
  Escenario: Permiso de ubicación denegado
    Dado que rechacé el permiso de ubicación
    Entonces el mapa se centra en el distrito
    Y la pantalla funciona con normalidad sin mostrar mi posición
    Y no se vuelve a pedir el permiso en cada visita

  @mockup
  Escenario: Controles de zoom
    Cuando presiono el botón "+"
    Entonces el mapa acerca la vista
    Cuando presiono el botón "−"
    Entonces el mapa aleja la vista

  @recomendado
  Escenario: Sin conexión se muestran los últimos datos descargados
    Dado que visité el mapa con conexión anteriormente
    Y ahora no tengo conexión
    Entonces veo las zonas de la última descarga
    Y un aviso "Actualizado el <fecha>" indica la antigüedad de los datos

  @recomendado
  Escenario: Error del servicio de datos
    Dado que el servicio de datos ambientales no responde
    Y no hay datos en caché
    Entonces veo un estado de error con el botón "Reintentar"
    Y al presionar "Reintentar" se vuelve a solicitar la información

  @recomendado
  Escenario: La fuente de los datos es visible
    Entonces veo la fuente de los datos ambientales citada en pantalla
    # Requisito de credibilidad: sin fuente citable, la sección no se publica.
