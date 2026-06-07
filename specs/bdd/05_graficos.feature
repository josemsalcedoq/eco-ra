# language: es
# Pantalla origen: Imagen 5 — "GRÁFICOS ESTADÍSTICOS".
# Mismo bloqueador de Fase 2 que el mapa: fuente de datos por decidir.

@fase2
Característica: Gráficos estadísticos ambientales
  Como usuario autenticado
  quiero ver indicadores y tendencias de contaminación del distrito
  para entender la evolución del problema

  Antecedentes:
    Dado que inicié sesión
    Y navego a la pantalla "Gráficos estadísticos"

  @mockup @smoke
  Escenario: Indicador por defecto
    Entonces el indicador "Calidad del aire" está seleccionado
    Y veo el período "Últimos 12 meses"

  @mockup
  Esquema del escenario: Cambiar de indicador
    Cuando selecciono el indicador "<indicador>"
    Entonces veo los gráficos correspondientes a "<indicador>"
    Y el indicador anterior deja de estar resaltado

    Ejemplos:
      | indicador        |
      | Residuos sólidos |
      | Agua             |
      | Ruido            |
      | Áreas verdes     |

  @mockup
  Escenario: Medidor del Índice de Calidad del Aire
    Dado que el ICA actual del distrito es 78
    Entonces el medidor marca 78 con la categoría "Moderado" en amarillo
    Y veo el texto "La calidad del aire es aceptable, aunque puede afectar a grupos sensibles."
    # El mockup solo confirma el par 78 → Moderado. La tabla completa de
    # cortes (Bueno / Moderado / Insalubre...) depende del estándar AQI que
    # se adopte — confirmar antes de implementar. Ver ClasificadorIcaTest.kt.

  @mockup
  Escenario: La tendencia y sus resúmenes se calculan de la serie
    Dado que existe la serie mensual de ICA de los últimos 12 meses
    Entonces veo la curva de tendencia con un punto por mes
    Y el "Promedio anual" es el promedio de la serie
    Y el "Mejor mes" es el de menor ICA y el "Peor mes" el de mayor ICA
    # En el mockup: promedio 78, mejor Mayo (45), peor Noviembre (112).
    # Estos valores deben derivarse de los datos, nunca venir fijos.

  @mockup
  Escenario: Comparativa anual con variación porcentual
    Dado que existen promedios anuales desde 2019
    Entonces veo un gráfico de barras por año
    Y veo la variación porcentual entre los dos últimos años
    Y una variación negativa se presenta como mejora, con flecha hacia abajo
    # Fórmula: (actual − anterior) / anterior × 100, redondeada a 1 decimal.
    # El mockup muestra −28.5% para 2023→2024.

  @mockup
  Escenario: Métricas de impacto en la comunidad
    Entonces veo la sección "Impacto en la comunidad" con sus métricas
    # Mockup: personas afectadas, casos respiratorios, reducción de áreas
    # verdes, emisiones de CO₂.

  @recomendado
  Escenario: Las métricas de salud citan su fuente
    Entonces cada métrica de impacto muestra su fuente y año
    # "1,245 personas afectadas" es una afirmación de salud pública: sin
    # fuente citable (MINSA, DIRESA, municipalidad) no se publica.

  @mockup
  Escenario: Llamado a la acción
    Cuando presiono "¿Qué puedo hacer?"
    Entonces veo recomendaciones concretas de acción

  @inferido
  Escenario: Cambiar el período recarga los datos
    Cuando cambio el período a un rango distinto
    Entonces la tendencia y los resúmenes se recalculan para ese rango

  @recomendado
  Esquema del escenario: Estados de carga, error y sin datos
    Dado que la carga de datos resulta en "<condición>"
    Entonces veo "<estado>"

    Ejemplos:
      | condición            | estado                                        |
      | solicitud en curso   | un indicador de carga                         |
      | error del servicio   | un mensaje de error con el botón "Reintentar" |
      | indicador sin datos  | el aviso "Aún no hay datos para este indicador" |
