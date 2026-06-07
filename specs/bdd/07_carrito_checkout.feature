# language: es
# Pantalla origen: NO HAY MOCKUP de carrito ni checkout. Feature INFERIDO del
# botón "+" de la Imagen 6, con el flujo de pago RECOMENDADO para Fase 1:
# checkout por WhatsApp + Yape/Plin, sin pasarela (ver informe, sección 7).
# La pasarela formal (Culqi / Mercado Pago / Izipay) entra en Fase 3.

@fase1 @inferido
Característica: Carrito y checkout por WhatsApp
  Como comprador
  quiero revisar mi carrito y enviar mi pedido por WhatsApp
  para coordinar el pago con Yape o Plin y la entrega

  Antecedentes:
    Dado que inicié sesión

  @inferido @smoke
  Escenario: El carrito calcula el total del pedido
    Dado que agregué 2 unidades del "Cuaderno ecológico" de S/ 18.90
    Y agregué 1 unidad del "Lapicero ecológico" de S/ 4.90
    Cuando abro el carrito
    Entonces veo cada producto con su cantidad y subtotal
    Y veo el total "S/ 42.70"

  @inferido
  Escenario: Modificar cantidades recalcula el total
    Dado que el carrito tiene 2 unidades del "Cuaderno ecológico" de S/ 18.90
    Cuando reduzco la cantidad a 1
    Entonces el total muestra "S/ 18.90"
    Cuando reduzco la cantidad a 0
    Entonces el producto desaparece del carrito

  @inferido
  Escenario: Eliminar un producto del carrito
    Dado que el carrito tiene dos productos distintos
    Cuando elimino uno de ellos
    Entonces el carrito muestra solo el producto restante
    Y el total se recalcula

  @inferido
  Escenario: Carrito vacío
    Dado que no agregué productos
    Cuando abro el carrito
    Entonces veo el aviso "Tu carrito está vacío"
    Y un acceso directo a "Productos"

  @inferido
  Escenario: El carrito persiste al cerrar la aplicación
    Dado que agregué productos al carrito
    Cuando cierro y vuelvo a abrir la aplicación
    Entonces el carrito conserva los productos y cantidades

  @recomendado @smoke
  Escenario: Enviar el pedido por WhatsApp
    Dado que el carrito tiene productos por un total de "S/ 42.70"
    Cuando presiono "Realizar pedido"
    Y completo nombre "María Quispe", teléfono "987654321" y zona de entrega "Zona Norte"
    Y presiono "Enviar pedido por WhatsApp"
    Entonces se abre WhatsApp con un mensaje prellenado que incluye:
      | contenido                                  |
      | la lista de productos con cantidades       |
      | el total "S/ 42.70"                        |
      | el nombre y la zona de entrega             |
      | la indicación de pago con Yape o Plin      |
    Y el pedido queda registrado con estado "Pendiente de confirmación"

  @recomendado
  Esquema del escenario: Validación de los datos de entrega
    Cuando completo nombre "<nombre>" y teléfono "<teléfono>"
    Y presiono "Enviar pedido por WhatsApp"
    Entonces veo el mensaje de error "<mensaje>"

    Ejemplos:
      | nombre       | teléfono   | mensaje                                  |
      |              | 987654321  | Ingresa tu nombre                        |
      | María Quispe | 12345      | El teléfono debe tener 9 dígitos         |
      | María Quispe | abc123456  | El teléfono solo puede contener números  |

  @recomendado
  Escenario: WhatsApp no está instalado
    Dado que el dispositivo no tiene WhatsApp instalado
    Cuando presiono "Enviar pedido por WhatsApp"
    Entonces veo el resumen del pedido con un botón para copiarlo
    Y las instrucciones de pago con Yape o Plin

  @inferido
  Escenario: Producto sin stock al momento del pedido
    Dado que un producto del carrito se quedó sin stock
    Cuando presiono "Realizar pedido"
    Entonces veo el aviso de qué producto no está disponible
    Y puedo quitarlo y continuar con el resto del pedido
