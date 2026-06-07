# language: es
# Pantallas origen: Imagen 3 — "Inicio" (hub) e Imagen 2 — "Propósito".

@fase1
Característica: Inicio y Propósito
  Como usuario autenticado
  quiero navegar entre las secciones y conocer la misión de ECO-RA
  para orientarme dentro de la aplicación

  Antecedentes:
    Dado que inicié sesión

  @mockup @smoke
  Escenario: El Inicio muestra los accesos a las cinco secciones
    Cuando veo la pantalla "Inicio"
    Entonces veo el logo de ECO-RA y el lema "Conoce, analiza y actúa por un futuro sostenible"
    Y veo accesos a "Inicio", "Propósito", "Mapa", "Gráficos estadísticos" y "Productos"

  @mockup
  Esquema del escenario: La barra inferior navega a cada sección
    Cuando presiono "<pestaña>" en la barra de navegación inferior
    Entonces veo la pantalla "<pantalla>"
    Y la pestaña "<pestaña>" se muestra resaltada

    Ejemplos:
      | pestaña   | pantalla               |
      | INICIO    | Inicio                 |
      | PROPÓSITO | Propósito              |
      | GRÁFICOS  | Gráficos estadísticos  |
      | MAPA      | Mapa                   |
      | PRODUCTOS | Productos              |

  @mockup
  Escenario: Contenido de la pantalla Propósito
    Cuando navego a "Propósito"
    Entonces veo la sección "¿Quiénes somos?"
    Y veo "Nuestra misión" y "Nuestro objetivo"
    Y veo los cuatro pilares: "Reducir", "Reciclar", "Reutilizar" y "Educar"
    Y veo el bloque "Juntos hacemos la diferencia" con "¡Súmate al cambio!"

  @mockup
  Escenario: La flecha de retroceso vuelve a la pantalla anterior
    Dado que navegué de "Inicio" a "Propósito"
    Cuando presiono la flecha de retroceso
    Entonces veo la pantalla "Inicio"

  @recomendado
  Escenario: "¡Súmate al cambio!" lleva a una acción concreta
    # En el mockup el botón es decorativo; debe desembocar en algo:
    Cuando presiono "¡Súmate al cambio!"
    Entonces veo la pantalla "Productos"

  @recomendado
  Escenario: El contenido de Propósito se actualiza sin publicar nueva versión
    Dado que el texto de la misión cambió en el servidor
    Cuando abro "Propósito" con conexión
    Entonces veo el texto actualizado
    Y sin conexión veo la última versión descargada

  @recomendado
  Escenario: El Inicio muestra contenido dinámico
    # El hub duplica la barra inferior; debe aportar algo propio.
    Cuando veo la pantalla "Inicio"
    Entonces veo un dato ambiental del día según mi zona
    Y veo un producto destacado de la tienda
