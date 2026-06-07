# language: es
# Pantalla origen: Imagen 6 — "PRODUCTOS — Productos ecológicos y reciclados".

@fase1
Característica: Catálogo de productos
  Como usuario
  quiero explorar los productos ecológicos por categoría
  para elegir y comprar

  Antecedentes:
    Dado que inicié sesión
    Y navego a la pantalla "Productos"

  @mockup @smoke
  Escenario: El catálogo muestra destacados y más productos
    Entonces veo la sección "Productos destacados"
    Y veo la sección "Más productos"
    Y cada tarjeta muestra foto, nombre, descripción corta y precio
    Y los enlaces "Ver todos" abren el listado completo

  @mockup
  Esquema del escenario: Formato de precio en soles
    Dado que un producto cuesta <monto> soles
    Entonces su precio se muestra como "<texto>"

    Ejemplos:
      | monto | texto    |
      | 18.9  | S/ 18.90 |
      | 4.9   | S/ 4.90  |
      | 3.5   | S/ 3.50  |
      | 28.9  | S/ 28.90 |

  @mockup
  Esquema del escenario: Filtrar por categoría
    Cuando presiono la categoría "<categoría>"
    Entonces solo veo productos de la categoría "<categoría>"
    Y el chip "<categoría>" se muestra seleccionado

    Ejemplos:
      | categoría  |
      | Cuadernos  |
      | Papelería  |
      | Accesorios |
      | Kits       |
      | Nuevos     |

  @mockup
  Escenario: La categoría "Todos" restaura el catálogo completo
    Dado que apliqué la categoría "Cuadernos"
    Cuando presiono "Todos"
    Entonces veo nuevamente el catálogo completo

  @recomendado
  Escenario: Categoría sin productos
    Dado que la categoría "Kits" no tiene productos disponibles
    Cuando presiono "Kits"
    Entonces veo el aviso "Aún no hay productos en esta categoría"

  @mockup
  Escenario: Los productos nuevos muestran la etiqueta "Nuevo"
    Dado que un producto fue marcado como nuevo en el catálogo
    Entonces su tarjeta muestra la etiqueta "Nuevo"

  @mockup
  Escenario: Marcar y desmarcar favorito
    Cuando presiono el corazón del "Cuaderno ecológico"
    Entonces el corazón se muestra relleno
    Cuando lo presiono nuevamente
    Entonces el corazón vuelve a mostrarse vacío

  @inferido
  Escenario: Los favoritos persisten por usuario
    Dado que marqué como favorito el "Cuaderno ecológico"
    Cuando cierro y vuelvo a abrir la aplicación con mi cuenta
    Entonces el "Cuaderno ecológico" sigue marcado como favorito

  @mockup
  Escenario: Agregar al carrito desde la tarjeta
    Cuando presiono el botón "+" del "Lapicero ecológico"
    Entonces el producto se agrega al carrito
    Y veo el contador del carrito incrementado en 1

  @inferido
  Escenario: Tocar una tarjeta abre el detalle del producto
    Cuando toco la tarjeta del "Kit ecológico"
    Entonces veo la pantalla de detalle con fotos, descripción completa, precio y stock

  @recomendado
  Escenario: No mostrar calificaciones ficticias
    # El mockup muestra ratings con conteos ("120 reseñas") que no existirán
    # en el lanzamiento. Mostrar números inventados daña la confianza.
    Dado que un producto no tiene reseñas reales
    Entonces su tarjeta no muestra estrellas ni conteo de reseñas
    Y las reseñas se habilitan en Fase 3, solo para compradores verificados

  @recomendado
  Escenario: Catálogo disponible sin conexión
    Dado que visité el catálogo con conexión anteriormente
    Y ahora no tengo conexión
    Entonces veo los productos de la última descarga
    Y al recuperar conexión el catálogo se actualiza
