# language: es
# Pantalla origen: Imagen 1 — "¡Bienvenido a ECO-RA!"
#
# NOTA DE DISEÑO: el mockup muestra cuatro campos (usuario, correo, contraseña,
# zona) en el login. Según el informe técnico, eso es un formulario de registro
# mal titulado: este feature especifica el login corregido (correo + contraseña)
# y los campos usuario/zona se trasladan a 02_registro.feature.

@fase1
Característica: Inicio de sesión
  Como usuario registrado de ECO-RA
  quiero iniciar sesión con mi correo y contraseña
  para acceder a las secciones de la aplicación

  Antecedentes:
    Dado que la aplicación está abierta en la pantalla "Iniciar sesión"

  @mockup @smoke
  Escenario: Inicio de sesión exitoso
    Dado que existe una cuenta con correo "vecino@correo.com" y contraseña "Eco2026!"
    Cuando ingreso "vecino@correo.com" en el campo "Correo electrónico"
    Y ingreso "Eco2026!" en el campo "Contraseña"
    Y presiono el botón "Iniciar sesión"
    Entonces veo la pantalla "Inicio"
    Y mi sesión queda persistida en el dispositivo

  @recomendado
  Esquema del escenario: Validación local antes de llamar al servicio
    Cuando ingreso "<correo>" en el campo "Correo electrónico"
    Y ingreso "<contraseña>" en el campo "Contraseña"
    Y presiono el botón "Iniciar sesión"
    Entonces veo el mensaje de error "<mensaje>"
    Y no se realiza ninguna llamada al servicio de autenticación

    Ejemplos:
      | correo            | contraseña | mensaje                              |
      |                   | Eco2026!   | Ingresa tu correo electrónico        |
      | correo-sin-arroba | Eco2026!   | El correo no tiene un formato válido |
      | vecino@correo.com |            | Ingresa tu contraseña                |

  @recomendado
  Escenario: Credenciales incorrectas
    Dado que no existe una cuenta con correo "otro@correo.com" y contraseña "MalaClave1"
    Cuando ingreso "otro@correo.com" y "MalaClave1" y presiono "Iniciar sesión"
    Entonces veo el mensaje "Correo o contraseña incorrectos"
    # Mensaje genérico a propósito: no revelar cuál de los dos campos falló.
    Y permanezco en la pantalla "Iniciar sesión"

  @mockup
  Escenario: Mostrar y ocultar contraseña
    Dado que escribí "Eco2026!" en el campo "Contraseña"
    Entonces el contenido del campo se muestra oculto con puntos
    Cuando presiono el ícono del ojo
    Entonces el contenido del campo se muestra en texto plano
    Cuando presiono el ícono del ojo nuevamente
    Entonces el contenido vuelve a mostrarse oculto

  @recomendado
  Escenario: Doble toque no envía dos solicitudes
    Dado que completé correo y contraseña válidos
    Cuando presiono "Iniciar sesión" dos veces seguidas
    Entonces se realiza una sola llamada al servicio de autenticación
    Y el botón se muestra deshabilitado mientras dura la solicitud

  @recomendado
  Escenario: Sin conexión a internet
    Dado que el dispositivo no tiene conexión
    Cuando completo credenciales válidas y presiono "Iniciar sesión"
    Entonces veo el mensaje "Sin conexión. Inténtalo de nuevo."
    Y el botón "Iniciar sesión" vuelve a estar habilitado

  @recomendado @smoke
  Escenario: Sesión persistente entre aperturas de la app
    Dado que inicié sesión anteriormente y no cerré sesión
    Cuando abro la aplicación
    Entonces veo la pantalla "Inicio" sin pasar por el login

  @recomendado
  Escenario: Recuperar contraseña
    Cuando presiono "¿Olvidaste tu contraseña?"
    Y ingreso "vecino@correo.com" y confirmo
    Entonces veo el mensaje "Te enviamos un correo para restablecer tu contraseña"
    # La confirmación se muestra aunque el correo no exista (no filtrar
    # qué correos están registrados).

  @recomendado
  Escenario: Iniciar sesión con Google
    Cuando presiono "Continuar con Google"
    Y completo el flujo de selección de cuenta de Google
    Entonces veo la pantalla "Inicio"
    Y si es mi primera vez, se me pide completar mi zona (ver 02_registro)

  @mockup
  Escenario: Navegar al registro
    Cuando presiono "Regístrate aquí"
    Entonces veo la pantalla "Registro"
