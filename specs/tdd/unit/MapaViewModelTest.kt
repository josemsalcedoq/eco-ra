/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/map/MapaViewModelTest.kt
 * Trazabilidad: specs/bdd/04_mapa.feature
 *
 * DECISIÓN DE DISEÑO: el ViewModel depende de la INTERFAZ
 * EnvironmentRepository. La fuente real (OpenAQ / SENAMHI / reportes
 * ciudadanos / carga manual) está pendiente de decisión y estas specs valen
 * para cualquiera — aquí se usa un fake en memoria.
 */
package com.ecora.app.ui.map

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class MapaViewModelTest {

    // Fake en memoria de la interfaz EnvironmentRepository.
    private lateinit var repositorio: FakeEnvironmentRepository
    private lateinit var viewModel: MapaViewModel

    private val zonaIndustrial = ZonaContaminada(
        id = "zi-norte",
        nombre = "Zona Industrial – Norte",
        nivel = NivelContaminacion.MUY_ALTA,
        tipos = setOf(TipoContaminacion.AIRE, TipoContaminacion.RESIDUOS),
        impacto = Impacto.ALTO,
    )
    private val rioVerde = ZonaContaminada(
        id = "rio-verde",
        nombre = "Río Verde",
        nivel = NivelContaminacion.MODERADA,
        tipos = setOf(TipoContaminacion.AGUA),
        impacto = Impacto.MEDIO,
    )

    @Before
    fun setUp() {
        repositorio = FakeEnvironmentRepository(zonas = listOf(zonaIndustrial, rioVerde))
        viewModel = MapaViewModel(repositorio)
    }

    // Origen: @mockup — pines por zona.
    @Test
    fun `al cargar se muestran todas las zonas del distrito`() = runTest {
        viewModel.cargar()
        assertThat(viewModel.uiState.value.zonasVisibles)
            .containsExactly(zonaIndustrial, rioVerde)
    }

    // Origen: @mockup — filtros por tipo.
    @Test
    fun `filtrar por Aire deja solo las zonas cuyo tipo incluye aire`() = runTest {
        viewModel.cargar()
        viewModel.onFiltroSeleccionado(Filtro.Tipo(TipoContaminacion.AIRE))

        assertThat(viewModel.uiState.value.zonasVisibles).containsExactly(zonaIndustrial)
        assertThat(viewModel.uiState.value.filtroActivo)
            .isEqualTo(Filtro.Tipo(TipoContaminacion.AIRE))
    }

    @Test
    fun `el filtro Todos restaura el mapa completo`() = runTest {
        viewModel.cargar()
        viewModel.onFiltroSeleccionado(Filtro.Tipo(TipoContaminacion.AIRE))
        viewModel.onFiltroSeleccionado(Filtro.Todos)

        assertThat(viewModel.uiState.value.zonasVisibles)
            .containsExactly(zonaIndustrial, rioVerde)
    }

    // Origen: @mockup — tarjeta al tocar un pin.
    @Test
    fun `seleccionar una zona muestra su tarjeta de resumen`() = runTest {
        viewModel.cargar()
        viewModel.onZonaSeleccionada("zi-norte")

        val tarjeta = viewModel.uiState.value.zonaSeleccionada
        assertThat(tarjeta?.nombre).isEqualTo("Zona Industrial – Norte")
        assertThat(tarjeta?.nivel).isEqualTo(NivelContaminacion.MUY_ALTA)
        assertThat(tarjeta?.impacto).isEqualTo(Impacto.ALTO)
    }

    // Origen: @mockup — resumen del distrito (cálculo en ResumenDistritoTest;
    // aquí solo se verifica que el estado lo expone).
    @Test
    fun `el estado expone el resumen del distrito calculado`() = runTest {
        viewModel.cargar()
        val resumen = viewModel.uiState.value.resumenDistrito
        assertThat(resumen).isNotNull()
        assertThat(resumen!!.porcentajes.values.sum()).isEqualTo(100)
    }

    // Origen: @recomendado — offline con caché y antigüedad visible.
    @Test
    fun `sin conexion se muestran los datos en cache con su fecha`() = runTest {
        repositorio.simularSinConexionConCache(
            zonas = listOf(zonaIndustrial),
            actualizadoEl = "2026-06-01",
        )
        viewModel.cargar()

        val estado = viewModel.uiState.value
        assertThat(estado.zonasVisibles).containsExactly(zonaIndustrial)
        assertThat(estado.avisoDatosDe).isEqualTo("2026-06-01")
    }

    // Origen: @recomendado — error sin caché.
    @Test
    fun `error de servicio sin cache muestra estado de error reintentable`() = runTest {
        repositorio.simularErrorSinCache()
        viewModel.cargar()

        assertThat(viewModel.uiState.value.error).isTrue()

        repositorio.restaurarServicio(listOf(zonaIndustrial, rioVerde))
        viewModel.onReintentar()

        assertThat(viewModel.uiState.value.error).isFalse()
        assertThat(viewModel.uiState.value.zonasVisibles).hasSize(2)
    }

    // Origen: @inferido — permiso de ubicación denegado no rompe la pantalla.
    @Test
    fun `con permiso de ubicacion denegado el mapa centra en el distrito`() = runTest {
        viewModel.onPermisoUbicacion(concedido = false)
        viewModel.cargar()

        val estado = viewModel.uiState.value
        assertThat(estado.mostrarPosicionUsuario).isFalse()
        assertThat(estado.centro).isEqualTo(Coordenadas.CENTRO_DISTRITO)
    }

    // Origen: @recomendado — fuente citada.
    @Test
    fun `el estado incluye la fuente de los datos para mostrarla en pantalla`() = runTest {
        viewModel.cargar()
        assertThat(viewModel.uiState.value.fuenteDatos).isNotEmpty()
    }
}
