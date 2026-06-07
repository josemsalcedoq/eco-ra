# language: es
# Pantalla origen: NO HAY MOCKUP de registro. Este feature es INFERIDO:
# absorbe los campos "Nombre de usuario" y "Zona" que la Imagen 1 muestra
# (incorrectamente) dentro del login, más el alta de correo/contraseña.

@fase1 @inferido
Característica: Registro de cuenta
  Como vecino del distrito
  quiero crear una cuenta indicando mi zona
  para recibir información ambiental relevante y comprar productos

  Antecedentes:
    Dado que estoy en la pantalla "Registro"

  @inferido @smoke
  Escenario: Registro exitoso
    Cuando ingreso "maria_eco" en "Nombre de usuario"
    Y ingreso "maria@correo.com" en "Correo electrónico"
    Y ingreso "Eco2026!" en "Contraseña"
    Y selecciono "Zona Norte" en el desplegable "Zona"
    Y acepto la política de privacidad
    Y presiono "Crear cuenta"
    Entonces mi cuenta queda creada
    Y veo la pantalla "Inicio" con la sesión iniciada

  @inferido
  Esquema del escenario: Validaciones de campos
    Cuando ingreso "<usuario>", "<correo>", "<contraseña>" y zona "<zona>"
    Y presiono "Crear cuenta"
    Entonces veo el mensaje de error "<mensaje>"
    Y la cuenta no se crea

    Ejemplos:
      | usuario   | correo            | contraseña | zona       | mensaje                                        |
      | ab        | maria@correo.com  | Eco2026!   | Zona Norte | El nombre de usuario debe tener al menos 3 caracteres |
      | maria eco | maria@correo.com  | Eco2026!   | Zona Norte | El nombre de usuario no puede contener espacios |
      | maria_eco | correo-invalido   | Eco2026!   | Zona Norte | El correo no tiene un formato válido           |
      | maria_eco | maria@correo.com  | corta1     | Zona Norte | La contraseña debe tener al menos 8 caracteres |
      | maria_eco | maria@correo.com  | sinnumeros | Zona Norte | La contraseña debe incluir al menos un número  |
      | maria_eco | maria@correo.com  | Eco2026!   |            | Selecciona tu zona                             |

  @inferido
  Escenario: Correo ya registrado
    Dado que ya existe una cuenta con el correo "maria@correo.com"
    Cuando completo el formulario con ese correo y presiono "Crear cuenta"
    Entonces veo el mensaje "Ya existe una cuenta con este correo"
    Y se me ofrece ir a "Iniciar sesión"

  @inferido
  Escenario: Lista de zonas cargada desde el servidor
    Cuando abro el desplegable "Zona"
    Entonces veo la lista de zonas del distrito ordenadas alfabéticamente
    # La lista vive en el backend para poder agregar zonas sin publicar
    # una nueva versión de la app.

  @inferido
  Escenario: Falla la carga de zonas
    Dado que el servicio de zonas no responde
    Cuando abro el desplegable "Zona"
    Entonces veo la opción "Reintentar"
    Y puedo completar el registro una vez recuperada la lista

  @recomendado
  Escenario: Consentimiento de datos personales obligatorio
    # Ley 29733 — Protección de Datos Personales (Perú): la app guarda
    # correo y zona (ubicación aproximada) del usuario.
    Cuando completo todos los campos sin marcar la política de privacidad
    Y presiono "Crear cuenta"
    Entonces veo el mensaje "Debes aceptar la política de privacidad"
    Y la cuenta no se crea
