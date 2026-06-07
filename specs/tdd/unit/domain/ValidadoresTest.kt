/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/domain/ValidadoresTest.kt
 * Trazabilidad: specs/bdd/01_autenticacion.feature, 02_registro.feature
 */
package com.ecora.app.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ValidadoresTest {

    // ---- Correo electrónico (origen: @recomendado — el mockup dice "Gmail",
    // se acepta cualquier proveedor) ----

    @Test
    fun `correo con formato valido es aceptado`() {
        assertThat(ValidadorCorreo.validar("vecino@correo.com")).isEqualTo(Resultado.Valido)
        assertThat(ValidadorCorreo.validar("maria.eco+1@sub.dominio.pe")).isEqualTo(Resultado.Valido)
    }

    @Test
    fun `correo vacio es rechazado con mensaje propio`() {
        val r = ValidadorCorreo.validar("")
        assertThat(r).isInstanceOf(Resultado.Invalido::class.java)
        assertThat((r as Resultado.Invalido).mensaje).isEqualTo("Ingresa tu correo electrónico")
    }

    @Test
    fun `correo sin arroba o sin dominio es rechazado`() {
        listOf("correo-sin-arroba", "a@", "@dominio.com", "a@b").forEach {
            assertThat(ValidadorCorreo.validar(it)).isInstanceOf(Resultado.Invalido::class.java)
        }
    }

    @Test
    fun `espacios al borde se ignoran antes de validar`() {
        assertThat(ValidadorCorreo.validar("  vecino@correo.com  ")).isEqualTo(Resultado.Valido)
    }

    // ---- Contraseña (origen: @inferido — reglas mínimas de registro) ----

    @Test
    fun `contrasena de 8 o mas caracteres con numero es valida`() {
        assertThat(ValidadorContrasena.validar("Eco2026!")).isEqualTo(Resultado.Valido)
    }

    @Test
    fun `contrasena menor a 8 caracteres es rechazada`() {
        val r = ValidadorContrasena.validar("corta1")
        assertThat((r as Resultado.Invalido).mensaje)
            .isEqualTo("La contraseña debe tener al menos 8 caracteres")
    }

    @Test
    fun `contrasena sin numeros es rechazada`() {
        val r = ValidadorContrasena.validar("sinnumeros")
        assertThat((r as Resultado.Invalido).mensaje)
            .isEqualTo("La contraseña debe incluir al menos un número")
    }

    // ---- Nombre de usuario (origen: @inferido — campo del mockup 1,
    // movido al registro) ----

    @Test
    fun `usuario de al menos 3 caracteres sin espacios es valido`() {
        assertThat(ValidadorUsuario.validar("maria_eco")).isEqualTo(Resultado.Valido)
    }

    @Test
    fun `usuario corto o con espacios es rechazado`() {
        assertThat(ValidadorUsuario.validar("ab")).isInstanceOf(Resultado.Invalido::class.java)
        assertThat(ValidadorUsuario.validar("maria eco")).isInstanceOf(Resultado.Invalido::class.java)
    }

    // ---- Teléfono peruano (origen: @recomendado — checkout, 07_carrito) ----

    @Test
    fun `telefono peruano de 9 digitos es valido`() {
        assertThat(ValidadorTelefono.validar("987654321")).isEqualTo(Resultado.Valido)
    }

    @Test
    fun `telefono con menos digitos o letras es rechazado`() {
        assertThat(ValidadorTelefono.validar("12345")).isInstanceOf(Resultado.Invalido::class.java)
        assertThat(ValidadorTelefono.validar("abc123456")).isInstanceOf(Resultado.Invalido::class.java)
    }
}
