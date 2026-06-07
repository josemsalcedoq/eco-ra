/*
 * ECO-RA — Especificación TDD de UI (red-first).
 * ESTE ARCHIVO NO COMPILA: las pantallas referenciadas aún no existen.
 * Destino: app/src/androidTest/java/com/ecora/app/ui/auth/LoginScreenTest.kt
 * Trazabilidad: specs/bdd/01_autenticacion.feature
 * Dependencias: androidx.compose.ui:ui-test-junit4.
 */
package com.ecora.app.ui.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun montarPantalla(estado: LoginUiState = LoginUiState()) {
        composeRule.setContent {
            LoginScreen(uiState = estado, onAccion = {})
        }
    }

    // Origen: @recomendado — login corregido: solo correo y contraseña.
    @Test
    fun muestra_solo_los_campos_de_correo_y_contrasena() {
        montarPantalla()
        composeRule.onNodeWithText("Correo electrónico").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()
        // Los campos del mockup que se movieron al registro NO aparecen:
        composeRule.onNodeWithText("Nombre de usuario").assertDoesNotExist()
        composeRule.onNodeWithText("Zona").assertDoesNotExist()
    }

    // Origen: @mockup — ícono del ojo.
    @Test
    fun el_icono_del_ojo_alterna_la_visibilidad_de_la_contrasena() {
        montarPantalla()
        composeRule.onNodeWithTag("campo_contrasena").performTextInput("Eco2026!")

        // Oculta por defecto.
        composeRule.onNodeWithText("Eco2026!").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Mostrar contraseña").performClick()
        composeRule.onNodeWithText("Eco2026!").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Ocultar contraseña").performClick()
        composeRule.onNodeWithText("Eco2026!").assertDoesNotExist()
    }

    // Origen: @recomendado — error visible bajo el formulario.
    @Test
    fun el_mensaje_de_error_se_muestra_en_pantalla() {
        montarPantalla(LoginUiState(error = "Correo o contraseña incorrectos"))
        composeRule.onNodeWithText("Correo o contraseña incorrectos").assertIsDisplayed()
    }

    // Origen: @recomendado — botón deshabilitado durante la carga.
    @Test
    fun el_boton_se_deshabilita_mientras_carga() {
        montarPantalla(LoginUiState(cargando = true))
        composeRule.onNodeWithText("Iniciar sesión").assertIsNotEnabled()

        montarPantalla(LoginUiState(cargando = false))
        composeRule.onNodeWithText("Iniciar sesión").assertIsEnabled()
    }

    // Origen: @mockup — enlaces de la pantalla.
    @Test
    fun muestra_los_enlaces_de_registro_y_recuperacion() {
        montarPantalla()
        composeRule.onNodeWithText("Regístrate aquí").assertIsDisplayed()
        composeRule.onNodeWithText("¿Olvidaste tu contraseña?").assertIsDisplayed()
    }
}
