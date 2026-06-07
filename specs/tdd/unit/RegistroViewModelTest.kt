/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/auth/RegistroViewModelTest.kt
 * Trazabilidad: specs/bdd/02_registro.feature (feature INFERIDO — sin mockup).
 */
package com.ecora.app.ui.auth

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RegistroViewModelTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var zonasRepository: ZonasRepository
    private lateinit var viewModel: RegistroViewModel

    private fun completarFormularioValido() {
        viewModel.onUsuarioCambiado("maria_eco")
        viewModel.onCorreoCambiado("maria@correo.com")
        viewModel.onContrasenaCambiada("Eco2026!")
        viewModel.onZonaSeleccionada(Zona("z-norte", "Zona Norte"))
        viewModel.onPoliticaAceptada(true)
    }

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        zonasRepository = mockk(relaxed = true)
        viewModel = RegistroViewModel(authRepository, zonasRepository)
    }

    @Test
    fun `registro exitoso crea la cuenta e inicia sesion`() = runTest {
        coEvery { authRepository.registrar(any()) } returns ResultadoAuth.Exito

        viewModel.eventos.test {
            completarFormularioValido()
            viewModel.onCrearCuenta()
            assertThat(awaitItem()).isEqualTo(EventoRegistro.NavegarAInicio)
        }
        coVerify {
            authRepository.registrar(match {
                it.usuario == "maria_eco" && it.zonaId == "z-norte"
            })
        }
    }

    @Test
    fun `zona sin seleccionar bloquea el registro`() = runTest {
        completarFormularioValido()
        viewModel.onZonaSeleccionada(null)
        viewModel.onCrearCuenta()

        assertThat(viewModel.uiState.value.error).isEqualTo("Selecciona tu zona")
        coVerify(exactly = 0) { authRepository.registrar(any()) }
    }

    // Origen: @recomendado — Ley 29733, consentimiento obligatorio.
    @Test
    fun `sin aceptar la politica de privacidad no se crea la cuenta`() = runTest {
        completarFormularioValido()
        viewModel.onPoliticaAceptada(false)
        viewModel.onCrearCuenta()

        assertThat(viewModel.uiState.value.error)
            .isEqualTo("Debes aceptar la política de privacidad")
        coVerify(exactly = 0) { authRepository.registrar(any()) }
    }

    @Test
    fun `correo ya registrado muestra error especifico`() = runTest {
        coEvery { authRepository.registrar(any()) } returns ResultadoAuth.CorreoYaRegistrado

        completarFormularioValido()
        viewModel.onCrearCuenta()

        assertThat(viewModel.uiState.value.error)
            .isEqualTo("Ya existe una cuenta con este correo")
    }

    @Test
    fun `las zonas se cargan del repositorio ordenadas alfabeticamente`() = runTest {
        coEvery { zonasRepository.obtenerZonas() } returns listOf(
            Zona("z2", "Zona Sur"), Zona("z1", "Zona Norte"),
        )

        viewModel.cargarZonas()

        assertThat(viewModel.uiState.value.zonas.map { it.nombre })
            .containsExactly("Zona Norte", "Zona Sur").inOrder()
    }

    @Test
    fun `si falla la carga de zonas se ofrece reintentar`() = runTest {
        coEvery { zonasRepository.obtenerZonas() } throws ErrorDeRed()

        viewModel.cargarZonas()

        assertThat(viewModel.uiState.value.errorZonas).isTrue()
        // y cargarZonas() puede invocarse de nuevo desde la UI (Reintentar)
    }
}
