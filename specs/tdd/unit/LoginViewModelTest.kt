/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/auth/LoginViewModelTest.kt
 * Trazabilidad: specs/bdd/01_autenticacion.feature
 * Dependencias de test: mockk, kotlinx-coroutines-test, turbine, truth.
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

class LoginViewModelTest {

    private lateinit var authRepository: AuthRepository // interfaz, mockeada
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        viewModel = LoginViewModel(authRepository)
    }

    @Test
    fun `el estado inicial tiene campos vacios y sin errores`() = runTest {
        val estado = viewModel.uiState.value
        assertThat(estado.correo).isEmpty()
        assertThat(estado.contrasena).isEmpty()
        assertThat(estado.error).isNull()
        assertThat(estado.cargando).isFalse()
    }

    // Origen: @recomendado — validación local antes de llamar al servicio.
    @Test
    fun `correo invalido muestra error y no llama al repositorio`() = runTest {
        viewModel.onCorreoCambiado("correo-sin-arroba")
        viewModel.onContrasenaCambiada("Eco2026!")
        viewModel.onIniciarSesion()

        assertThat(viewModel.uiState.value.error)
            .isEqualTo("El correo no tiene un formato válido")
        coVerify(exactly = 0) { authRepository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `contrasena vacia muestra error y no llama al repositorio`() = runTest {
        viewModel.onCorreoCambiado("vecino@correo.com")
        viewModel.onIniciarSesion()

        assertThat(viewModel.uiState.value.error).isEqualTo("Ingresa tu contraseña")
        coVerify(exactly = 0) { authRepository.iniciarSesion(any(), any()) }
    }

    // Origen: @mockup — inicio de sesión exitoso.
    @Test
    fun `login exitoso emite evento de navegacion a Inicio`() = runTest {
        coEvery { authRepository.iniciarSesion("vecino@correo.com", "Eco2026!") } returns
            ResultadoAuth.Exito

        viewModel.eventos.test {
            viewModel.onCorreoCambiado("vecino@correo.com")
            viewModel.onContrasenaCambiada("Eco2026!")
            viewModel.onIniciarSesion()

            assertThat(awaitItem()).isEqualTo(EventoLogin.NavegarAInicio)
        }
    }

    // Origen: @recomendado — mensaje genérico, no revelar cuál campo falló.
    @Test
    fun `credenciales incorrectas muestran mensaje generico`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns
            ResultadoAuth.CredencialesInvalidas

        viewModel.onCorreoCambiado("otro@correo.com")
        viewModel.onContrasenaCambiada("MalaClave1")
        viewModel.onIniciarSesion()

        assertThat(viewModel.uiState.value.error)
            .isEqualTo("Correo o contraseña incorrectos")
    }

    // Origen: @recomendado — sin conexión.
    @Test
    fun `error de red muestra mensaje de sin conexion y rehabilita el boton`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns
            ResultadoAuth.SinConexion

        viewModel.onCorreoCambiado("vecino@correo.com")
        viewModel.onContrasenaCambiada("Eco2026!")
        viewModel.onIniciarSesion()

        val estado = viewModel.uiState.value
        assertThat(estado.error).isEqualTo("Sin conexión. Inténtalo de nuevo.")
        assertThat(estado.cargando).isFalse()
    }

    // Origen: @recomendado — doble toque no envía dos solicitudes.
    @Test
    fun `doble toque realiza una sola llamada al repositorio`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns ResultadoAuth.Exito

        viewModel.onCorreoCambiado("vecino@correo.com")
        viewModel.onContrasenaCambiada("Eco2026!")
        viewModel.onIniciarSesion()
        viewModel.onIniciarSesion() // segundo toque mientras carga

        coVerify(exactly = 1) { authRepository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `escribir limpia el error anterior`() = runTest {
        viewModel.onIniciarSesion() // fuerza un error de validación
        viewModel.onCorreoCambiado("v")
        assertThat(viewModel.uiState.value.error).isNull()
    }
}
