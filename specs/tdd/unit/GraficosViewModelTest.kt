/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/stats/GraficosViewModelTest.kt
 * Trazabilidad: specs/bdd/05_graficos.feature
 * Igual que el mapa: depende de la interfaz EnvironmentRepository (fake aquí).
 */
package com.ecora.app.ui.stats

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GraficosViewModelTest {

    private lateinit var repositorio: FakeEnvironmentRepository
    private lateinit var viewModel: GraficosViewModel

    @Before
    fun setUp() {
        repositorio = FakeEnvironmentRepository.conSeriesDeEjemplo()
        viewModel = GraficosViewModel(repositorio)
    }

    // Origen: @mockup — indicador por defecto.
    @Test
    fun `el indicador por defecto es calidad del aire con periodo de 12 meses`() = runTest {
        viewModel.cargar()
        val estado = viewModel.uiState.value
        assertThat(estado.indicador).isEqualTo(Indicador.CALIDAD_DEL_AIRE)
        assertThat(estado.periodo).isEqualTo(Periodo.ULTIMOS_12_MESES)
    }

    // Origen: @mockup — cambiar de indicador.
    @Test
    fun `cambiar de indicador carga los datos de ese indicador`() = runTest {
        viewModel.cargar()
        viewModel.onIndicadorSeleccionado(Indicador.RUIDO)

        val estado = viewModel.uiState.value
        assertThat(estado.indicador).isEqualTo(Indicador.RUIDO)
        assertThat(repositorio.ultimoIndicadorSolicitado).isEqualTo(Indicador.RUIDO)
    }

    // Origen: @mockup — los resúmenes se derivan de la serie, no vienen fijos.
    @Test
    fun `promedio, mejor y peor mes provienen de la serie cargada`() = runTest {
        repositorio.serieIca = listOf(
            MedicionMensual("May", 45), MedicionMensual("Nov", 112),
            MedicionMensual("Feb", 78),
        )
        viewModel.cargar()

        val resumen = viewModel.uiState.value.resumenSerie
        assertThat(resumen?.mejorMes?.mes).isEqualTo("May")
        assertThat(resumen?.peorMes?.mes).isEqualTo("Nov")
        assertThat(resumen?.promedioAnual).isEqualTo((45 + 112 + 78) / 3)
    }

    // Origen: @mockup — variación anual presentada como mejora si es negativa.
    @Test
    fun `la variacion anual se calcula entre los dos ultimos anios`() = runTest {
        repositorio.promediosAnuales = mapOf(2023 to 100.0, 2024 to 71.5)
        viewModel.cargar()

        val variacion = viewModel.uiState.value.variacionAnual
        assertThat(variacion?.porcentaje).isEqualTo(-28.5)
        assertThat(variacion?.esMejora).isTrue()
    }

    // Origen: @recomendado — métricas de salud con fuente.
    @Test
    fun `las metricas de impacto incluyen fuente y anio`() = runTest {
        viewModel.cargar()
        viewModel.uiState.value.metricasImpacto.forEach { metrica ->
            assertThat(metrica.fuente).isNotEmpty()
            assertThat(metrica.anio).isGreaterThan(2000)
        }
    }

    // Origen: @recomendado — estados de carga, error y sin datos.
    @Test
    fun `mientras carga se expone el estado cargando`() = runTest {
        repositorio.simularRespuestaLenta()
        viewModel.cargar()
        assertThat(viewModel.uiState.value.cargando).isTrue()
    }

    @Test
    fun `error del servicio expone estado reintentable`() = runTest {
        repositorio.simularErrorSinCache()
        viewModel.cargar()
        assertThat(viewModel.uiState.value.error).isTrue()
    }

    @Test
    fun `indicador sin datos muestra el aviso correspondiente`() = runTest {
        repositorio.sinDatosPara(Indicador.AREAS_VERDES)
        viewModel.cargar()
        viewModel.onIndicadorSeleccionado(Indicador.AREAS_VERDES)

        assertThat(viewModel.uiState.value.sinDatos).isTrue()
    }
}
